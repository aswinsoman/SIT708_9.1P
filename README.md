# Lost & Found App

A simple Android application built with Java and SQLite to help users post and track lost and found items.

## Features
- **Create Advert**: Post new items with details (Type, Name, Phone, Description, Date, Location, Category).
- **Image Support**: Upload an image for each post (automatically resized for performance).
- **Lost & Found List**: View all posts with relative time (e.g., "2 days ago") and filter by category.
- **Detail View**: View full details of a post and remove it when the item is found.
- **Location Picking**: Pick locations using **Google Places Autocomplete** or your device's **GPS**.
- **Show on Map**: View all posted items on an interactive **Google Map**.
- **Radius Search**: Filter items on the map based on distance (km) from your current location.

## How to Build
1. Open the project in Android Studio.
2. **Important**: Replace `YOUR_API_KEY` in `AndroidManifest.xml` and `CreateAdvertActivity.java` with a valid Google Maps API Key.
3. Build the project using Gradle.
4. Run on an Android device or emulator.

## Tech Stack
- **Language**: Java
- **Database**: SQLite (Version 2 with Lat/Lng support)
- **Maps & Location**: Google Maps SDK, Google Places API, Fused Location Provider
- **UI**: XML Layouts with Material Design Components
