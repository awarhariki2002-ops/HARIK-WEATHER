# HARIK WEATHER

Android weather app starter project with Kurdish, Arabic and English UI, city search, GPS location and 7-day forecast.

Weather data is provided by Open-Meteo (no API key required).

## Build APK using only a phone

1. Create a GitHub account (if needed).
2. In your mobile browser, create a new empty repository named `HARIK-WEATHER`.
3. Upload all files and folders from this project ZIP to the repository. Keep the folder structure, including `.github/workflows/build-apk.yml`.
4. Open the repository's **Actions** tab and choose **Build HARIK WEATHER APK**.
5. Tap **Run workflow**. Wait for the workflow to finish successfully.
6. Open the completed workflow run, scroll to **Artifacts**, and download `HARIK-WEATHER-APK`.
7. Extract the downloaded artifact ZIP. Install `app-debug.apk` on your Android phone.

If GitHub's mobile upload interface does not show hidden folders, use the repository web upload flow that supports `.github/workflows`, or create the workflow file directly in GitHub using that exact path.

## Notes
- This is a first working starter build, not a Play Store release.
- GPS needs location permission and device location enabled. City search works without GPS.
- Weather data requires an internet connection.
- The app uses a debug APK for personal testing. A release APK requires signing before distribution.
