# Atmos Weather

A native Android weather app built from the original WeatherApi project. Kotlin, Android Views, ViewModel, LiveData, coroutines and Retrofit keep the interface separate from network requests.

## What works

- City search with a location picker for ambiguous names.
- Current conditions, feels-like temperature and daily high/low.
- Twelve hourly forecasts and a seven-day outlook with temperature ranges.
- Wind, humidity, UV index, pressure, sunrise and sunset.
- Celsius/Fahrenheit conversion with a saved preference.
- Last successful forecast saved on the device. Failed updates keep that forecast visible and label it as saved.
- Loading, empty-search, no-results and connection-error states.
- City-local times, including time zones with half-hour offsets.

No account, location permission or API key is needed. The decorative weather illustrations are drawn natively; weather readings come from the API, not sample data.

## Build and run

Use JDK 17 and Android SDK 35. The included wrapper downloads Gradle 8.7; Android Gradle Plugin is pinned to 8.6.1. Set `ANDROID_HOME` or create an untracked `local.properties` with `sdk.dir` pointing to your SDK.

```powershell
./gradlew.bat assembleDebug testDebugUnitTest lintDebug
./gradlew.bat installDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. Minimum Android version: 7.0 (API 24). A debug APK is suitable for trying the project; a store release needs a private signing key.

## Data and scope

[Open-Meteo Forecast API](https://open-meteo.com/en/docs) supplies model-based weather. [Open-Meteo Geocoding](https://open-meteo.com/en/docs/geocoding-api) supplies place search, based on GeoNames. Attribution is also linked in the app. The public API is for non-commercial use under the provider's [terms](https://open-meteo.com/en/terms); review licensing and rate limits before commercial distribution.

The cache stores one forecast and the unit preference in app-private SharedPreferences. It does not download new forecasts without a connection. City search needs a connection. There is no background tracking or account backend.

The old login/signup screens were navigation-only placeholders, so the app now opens directly to the weather. The hardcoded RapidAPI credential was removed from the current source; the repository owner should revoke that old credential because it remains in Git history.

## Verification

Local JVM tests cover conversions, weather codes, compass wrapping, API JSON mapping and hourly selection. Android UI checks cover startup, search validation and switching units. Run device checks with:

```powershell
./gradlew.bat connectedDebugAndroidTest
```

`app/src/test/resources/forecast.json` is a captured API response used only by unit tests. It is never bundled as app weather or used for showcase footage.
