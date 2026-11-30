# Event Finder (user app)

React Native (Expo) cross-platform app for COMP1786, features g) and h).
It reads the events uploaded by the Android admin app from Firebase Realtime Database,
searches them by name and date, shows each event's sessions and keeps favourites on the phone.

## Requirements

- Node.js 20 or later
- JDK 17 and the Android SDK (the one installed by Android Studio)
- A running Android emulator or a connected phone

## Set up

    npm install

The database URL is in `src/config.js`. It must match `firebase_database_url` in the admin
app's `app/src/main/res/values/cloud_config.xml`.

## Run

    npx expo run:android

This builds the Android app, installs it on the emulator and starts the Metro bundler.
Later runs only need `npx expo start` while the app is installed.

## Test

    npm test

## Code

| File | What it does |
| --- | --- |
| `App.js` | Tabs (Events, Favourites) and the Event details screen |
| `src/services/eventService.js` | Downloads `events.json` from Firebase, saves a copy for offline use |
| `src/services/eventSearch.js` | Search by name and date (feature g) |
| `src/services/favouriteService.js` | Saves favourite ids with AsyncStorage (feature h) |
| `src/FavouritesContext.js` | Shares the favourites with every screen |
| `src/screens/EventListScreen.js` | Event list with search, pull to refresh and stars |
| `src/screens/EventDetailsScreen.js` | One event with its sessions and a Favourite button |
