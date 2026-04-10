package nl.hva.myplaces.viewmodel

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import nl.hva.myplaces.repository.AuthRepository
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _user = MutableStateFlow(authRepository.getCurrentUser())
    val user = _user.asStateFlow()

    var updateMessage by mutableStateOf<String?>(null)

    var isUpdating by mutableStateOf(false)
        private set

    var profileImageUri = MutableStateFlow<Uri?>(null)
        private set

    fun setProfileImage(uri: Uri?) {
        profileImageUri.value = uri
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onLoggedOut()
        }
    }

    fun updateProfile(username: String, email: String, password: String) {
        viewModelScope.launch {
            try {
                if (username != _user.value?.displayName && username.isNotBlank()) {
                    authRepository.updateUsername(username);
                }

                if (email != _user.value?.email && email.isNotBlank()) {
                    authRepository.updateEmail(email)
                }

                if (password.isNotBlank()) {
                    authRepository.updatePassword(password)
                }

                _user.value = authRepository.getCurrentUser()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateUsername(username: String) {
        viewModelScope.launch {
            try {
                if (username != _user.value?.email && username.isNotBlank()) {
                    authRepository.updateUsername(username)
                }
                _user.value = authRepository.getCurrentUser()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateProfilePicture(imageUri: Uri) {
        viewModelScope.launch {
            try {
                isUpdating = true

                val downloadUrl = authRepository.uploadProfileImage(imageUri)

                authRepository.updatePhotoUrl(downloadUrl)

                _user.value = authRepository.getCurrentUser()

                updateMessage = "Profile picture updated!"
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Failed to update profile picture", e)
                updateMessage = "Failed to update picture"
            } finally {
                isUpdating = false
            }
        }
    }

}