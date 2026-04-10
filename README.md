# MyPlaces

MyPlaces is a project of a gamified mobile app allowing users to discover and unlock nearby locations using their geolocation. 
Project developed as part of team assignment at Hogeschool van Amsterdam

## Main Features
- Discover nearby locations based on geolocation
- Unlock places within a defined radius (“fog of war” concept)
- Add new locations with name, description, photo, and rating
- Store and manage favourite places
- Build walking routes to selected locations

## Tech Stack
- Android (Jetpack Compose)
- Kotlin
- Google Maps SDK
- Firebase Authentication
- Firebase Firestore
- Hilt (DI)

## Architecture

The app relies on the MVVM (Model-View-ViewModel) pattern:
- UI built with Jetpack Compose
- ViewModels handle UI logic 
- Repository layer manages data access 
- Firebase Firestore used for persistent storage.


## Personal contribution 
- Implemented interactive map-based landing screen using Google Maps
- Integrated Google Places API to retrieve nearby location data
- Developed Firestore functionality for:
-- creating and sharing user-generated locations
-- storing and retrieving user favourites

## Functionality contributed by other teammates:
- routing 
- authentication
- user profile 
are not included in this showcase version .

## What  I would improve

- Complete the “fog of war” functionality so that unexplored areas remain hidden rather than filtering visible locations


## 📸 Screenshots

![Add New Location](screenshots/myplaces1.jpg) 
![See new location on map - blue marker ](screenshots/myplaces2.jpg )
![Add new location to favourites ](screenshots/myplaces3.jpg )
![See new location on map - green marker (favourites)](screenshots/myplaces4.jpg )
![Delete new location from  favourites ](screenshots/myplaces5.jpg )
![Route to location](screenshots/myplaces7.jpg )
![List of saved locations (favourites)](screenshots/myplaces6.jpg )

