# Event Finder (user app)

.NET MAUI hybrid app for COMP1786. It reads the events uploaded by the Android admin app
from Firebase Realtime Database, searches them by name and date, and keeps favourites on the phone.

## Requirements

- .NET 10 SDK with the `maui-android` workload (`dotnet workload install maui-android`)
- JDK 17 and an Android SDK with platform android-36
- A running Android emulator or a connected phone

## Set up

Put the database URL in `AppConfig.cs`. It must match `firebase_database_url` in the admin
app's `app/src/main/res/values/cloud_config.xml`.

## Run

    dotnet build -f net10.0-android -t:Run

On this project's Mac the SDK is in `~/dotnet10`, so first run:

    export DOTNET_ROOT=~/dotnet10 PATH=~/dotnet10:$PATH
    export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home

and add `-p:AndroidSdkDirectory=$HOME/Library/Android/sdk -p:JavaSdkDirectory=$JAVA_HOME`.

The first screen takes about 20 seconds to appear in a Debug build on an emulator.
