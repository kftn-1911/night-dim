# Night Dim

A tiny Android app that adds a **Night Dim** button to the pull-down Quick Settings bar. Tap it to put a dark see-through layer over the whole screen. This makes the phone dimmer than the normal minimum brightness, which helps when you use it at night.

## Features
- A Quick Settings tile that turns dimming on and off with one tap.
- A darkness slider from 10% to 80%. Long-press the tile to open it.
- An ongoing notification with a **Turn off** button while dimming is on.
- No ads, no internet permission, no dependencies. The APK is about 15 KB.

Darkness stops at 80% because Android 12 and later block taps through overlays darker than that.

## Install
Download `NightDim-1.0.apk` from the [latest release](../../releases/latest) and open it on your phone. Or build it yourself:

```
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Setup
1. Open Night Dim and allow **Display over other apps**.
2. Tap **Add button to the top bar**, or edit your Quick Settings tiles and drag **Night Dim** in.
3. For the darkest result, also turn your normal brightness all the way down.

Needs Android 8.0 or later.

## License
MIT. See [LICENSE](LICENSE).
