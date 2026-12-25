# AdMob App

[![CI](https://github.com/halilozel1903/AdMobApp/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/AdMobApp/actions/workflows/ci.yml)

![AdMob by Google](docs/admob.png)

The three common ad formats of the Google Mobile Ads SDK in one Android app, in Kotlin with XML layouts.

| Format | In this app |
| --- | --- |
| Banner | Stays at the bottom of the screen |
| Interstitial | Fills the screen on the way to the next screen |
| Rewarded | Gives the user coins for watching it |

## Screenshots

| Banner | Interstitial | Rewarded |
| :---: | :---: | :---: |
| <img src="docs/screenshots/home.png" width="220" alt="Banner"> | <img src="docs/screenshots/interstitial.png" width="220" alt="Interstitial"> | <img src="docs/screenshots/rewarded.png" width="220" alt="Rewarded"> |

## How it works

Everything is in [`MainActivity`](app/src/main/java/com/halil/ozel/admobapp/MainActivity.kt):

1. `MobileAds.initialize` starts the SDK on a background thread. The app ID is in the [manifest](app/src/main/AndroidManifest.xml).
2. The full-screen ads load ahead of time. Each button is enabled when its ad is ready.
3. A full-screen ad can be shown once, so a `FullScreenContentCallback` loads the next one when it closes.
4. Coins are only added in the reward callback. Closing the ad early gives nothing.

## Use your own ads

The project uses Google's public sample IDs, so it always shows test ads. Before you publish an app, create it in the [AdMob console](https://apps.admob.com) and replace the IDs in the manifest, in `activity_main.xml` and in `MainActivity.kt`. Keep the sample IDs while you develop, because clicks on your own live ads can get your account suspended. In the EEA and the UK you must also ask for consent, for example with the [User Messaging Platform](https://developers.google.com/admob/android/privacy).

For one format at a time, in Java, see [AdMobApps](https://github.com/halilozel1903/AdMobApps) and [AdMobInterstitialAds](https://github.com/halilozel1903/AdMobInterstitialAds).

## Articles in Turkish

- [AdMob on Android](https://halilozel1903.medium.com/androidde-admob-kullanımı-757ecbd609ac)
- [Banner ads](https://halilozel1903.medium.com/android-banner-reklam-518d8b910938)
- [Interstitial ads](https://halilozel1903.medium.com/android-interstitial-reklam-8b1cbd827703)
- [Rewarded ads](https://halilozel1903.medium.com/android-rewarded-reklam-1d6788c9f6f5)

## Run it

Open the project in a current Android Studio and run the `app` configuration, or build it from the command line with JDK 21:

```bash
git clone https://github.com/halilozel1903/AdMobApp.git
cd AdMobApp
./gradlew installDebug
```

## Support

If this project helped you, you can [buy me a coffee](https://www.buymeacoffee.com/halilozel1903).

## License

MIT, see [LICENSE](LICENSE).
