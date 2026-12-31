# pDiablo for Android

[Русский](README.ru.md) · [F-Droid packaging](fdroid/README.md) · [Online tables](https://pdiablo.me/poker/)

Practice Texas Hold’em outs on your phone. You see your two cards and either the flop or the turn. Pick how many unseen cards complete the requested hand, then compare your answer with the exact cards and the probability of hitting on the next draw.

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="240" alt="Counting outs for three of a kind"> <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="240" alt="Two nines out of 47 unseen cards">

Here you hold a nine and see another nine on the flop. The chance of hitting a third nine on the turn is 2/47, about 4.3%. Opponents may still win. The exercise only counts the specified combination and requires a contribution from your hand. A straight flush also completes a straight or a flush.

## Editions

| Gradle variant | Application ID | What happens when you open it |
| --- | --- | --- |
| fdroidRelease | me.pdiablo.poker | Native offline trainer. Tap **Play online** to open the website in a browser. |
| fdroidPreview | me.pdiablo.poker.preview | Same trainer, signed locally with an Android debug key for testing. |
| directRelease | me.pdiablo.poker.test | Fullscreen Trusted Web Activity for the website distribution. Uses the existing browser session or starts Google sign-in. |

The trainer supports English, Russian, German, French, Spanish, Portuguese, Japanese, Korean and Chinese. It works in portrait and landscape, retains the current exercise when rotated and keeps the score in the current activity. Online play uses virtual chips. There is no cash wagering.

In the website edition, the table and lobby fit on one screen. Tap your profile to change languages or see how to play. Tap the hand number at the table for hand history. Long lists scroll inside their own panels.

## Appearance and online names

Tap the sun or moon at the top to switch themes without changing the deal. The offline trainer saves the preference locally. Online tables have a separate toggle next to the sound button on Android. The browser remembers the online setting. Custom names are limited to ten characters. The lobby adjusts the font size and wraps wider names to keep them readable beside the edit button.

## Table reactions

Tap your avatar to pick a reaction. Laughter and flying cards continue across deals. While a reaction plays, the icons turn grey and play continues. The little devil has two different takes for each emotion. Tap the flying cards next to another player to toss the deck. Use the speaker button to mute game effects. Voice chat has its own controls. [Try the reactions](https://pdiablo.me/#reactions).

## Voice and video at online tables

In the browser and the Android website edition, tap the microphone for voice or the camera for video with sound at an online table. Allow device access in the browser. You can mute yourself separately.

Tap the headphones button (Listen in) to mute every other player and replace their video with avatars. Tap again to hear and see them. The game remembers this setting on your device. If you have enabled your own mic or camera, you are still sharing until you turn them off with their separate buttons. The speaker controls game sounds. You can receive other players’ streams with both your devices off.

Your microphone and camera start off on first use. Backgrounding stops capture. Returning to a table restores the devices you left on if the browser still grants permission. Turn them off at the table to keep them off next time. The site stores preferences including game mode, table size and tournament options locally on your device.

Up to five players connect directly over WebRTC. Participants may see each other’s IP addresses. Network discovery uses Google STUN. Some networks block direct calls. The device crops the camera feed locally and shares a close-up when exactly one face is detected. Otherwise players see the game avatar.

## Website edition updates

The game loads from the website. New features can appear without installing an APK. Game preferences stay in the site data of the browser profile used to play.

Since 0.4.3, each full launch checks [the release file](https://pdiablo.me/android/release.json) without sending account details. The launcher waits up to 1.5 seconds and uses a cached response up to six hours old only if the request fails or times out. The lobby checks again on return, when connectivity resumes and every 30 minutes while visible. Offers stay out of active games. To check manually, open your lobby profile and tap **Check for updates**. The launcher passes the installed version and any active reminder delay in the URL fragment for the current tab only.

If a newer version is available, tap **Download APK** and open the downloaded file to confirm the installation. **Remind me tomorrow** skips that version for 24 hours. An earlier installation needs one manual update. The offline edition uses the F-Droid client for updates.

## Build from source

Use OpenJDK 17, Android SDK platform 36 and Build Tools 35.0.0. Set ANDROID_HOME to the SDK directory and JAVA_HOME to the JDK directory. The pinned Gradle wrapper downloads Gradle 8.11.1 on first use. Dependencies are resolved from Google Maven and Maven Central. No IDE, API key, account or signing secret is needed.

```sh
git clone https://github.com/elabunsky/pdiablo-android.git
cd pdiablo-android
git switch --detach v0.3.1
./test-deals.sh
./gradlew :app:lintFdroidRelease :app:assembleFdroidRelease :app:assembleFdroidPreview
adb install -r app/build/outputs/apk/fdroid/preview/app-fdroid-preview.apk
```

The unsigned store artifact is `app/build/outputs/apk/fdroid/release/app-fdroid-release-unsigned.apk`. Use the separate preview for local installation. The Android package manager requires the same signing key for app updates.

For the website edition, from the 0.4.11 source tree run `./test-updates.sh` and `./gradlew :app:assembleDirectRelease`. Sign the resulting unsigned APK externally. A fullscreen Trusted Web Activity requires the corresponding certificate fingerprint in the domain’s public Digital Asset Links file. Test a signed build with `./verify-release.sh /path/to/signed.apk /path/to/assetlinks.json`. A different certificate may open the site with browser controls.

## Privacy and scope

The F-Droid build declares no Android permissions and includes no network client, ad SDK, analytics or Google sign-in code. Practice runs entirely on the device. Opening the optional online tables hands an HTTPS URL to your browser. The browser and the separate proprietary service then handle network requests, accounts, cookies and game state. Online play needs a connection. Guests can play without signing in.

This repository contains the Android source, tests, build configuration and listing materials. The online service, web game, desktop software and signing keys are separate. Report Android bugs in [Issues](https://github.com/elabunsky/pdiablo-android/issues). Include Android version, variant, language and steps to reproduce. Keep login data and private messages out of reports.

## License

Copyright © 2026 pDiablo contributors. The Android client, its artwork and listing materials are released under [GPL-3.0-only](LICENSE), without warranty. The Gradle wrapper remains under [Apache-2.0](LICENSES/Apache-2.0.txt). The direct variant resolves the open source Android Browser Helper and AndroidX Browser libraries under Apache-2.0. The license of this repository applies only to the material distributed here.
