package nl.hva.myplaces.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.google.android.gms.maps.model.LatLng
import nl.hva.myplaces.data.Location
import java.io.File
import java.util.UUID


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLocationBottomSheet(
    latLng: LatLng,
    onDismiss: () -> Unit,
    onSave: (Location) -> Unit
) {
    val context = LocalContext.current

    var newLocName by remember { mutableStateOf("") }
    var newLocDescription by remember { mutableStateOf("") }
    var newLocRating by remember { mutableStateOf(0.0) }
    var newLocImageUri by remember { mutableStateOf<Uri?>(null) }

    val cameraImageUri = remember {
        val imageFile = File.createTempFile(
            "photo_",
            ".jpg",
            context.cacheDir
        )
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        newLocImageUri = uri
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) newLocImageUri = cameraImageUri
    }


    ModalBottomSheet(
        onDismiss,
        containerColor = MaterialTheme.colorScheme.background

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(text = "Add new location", style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField(
                value = newLocName,
                onValueChange = { newLocName = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newLocDescription,
                onValueChange = { newLocDescription = it },
                label = { Text("Enter Description") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            StarRatingBar(
                maxStars = 5,
                rating = newLocRating,
                onRatingChanged = { newLocRating = it }
            )
            Spacer(Modifier.height(8.dp))

            newLocImageUri?.let {
                Spacer(Modifier.height(8.dp))
                AsyncImage(
                    model = it,
                    contentDescription = "Selected photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Text("From gallery")
                }

                OutlinedButton(
                    onClick = {
                        cameraLauncher.launch(cameraImageUri)
                    }
                ) {
                    Text("Take photo")
                }
            }


            Button(
                {
                    val location = Location(
                        id = UUID.randomUUID().toString(),
                        displayName = newLocName,
                        description = newLocDescription,
                        rating = newLocRating,
                        coordinates = "${latLng.latitude},${latLng.longitude}",
                        photoUri = newLocImageUri?.toString()
                    )
                    onSave(location)
                },
                enabled = newLocName.isNotBlank()
            ) {
                Text("Save")
            }


        }
    }
}

