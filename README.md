# EvilHack for Android

An Android port of [EvilHack](https://github.com/k21971/EvilHack) 0.9.3 by Keith Simpson (k21971), built on
the ForkFront front end from [gurrhack/NetHack-Android](https://github.com/gurrhack/NetHack-Android).

**Status: pre-release.** It is playable and has been tested on a phone, but it
has not been tested on many devices and some bugs are likely. Bug reports are
welcome.

## Install

1. Download `EvilHack-Android-1.0.0.apk` from the Releases page of this repository.
2. Copy the APK to your phone and open it. Allow "install unknown apps" for your
   file manager if Android asks.
3. The app is called **EvilHack** (package `com.tbd.EvilHack`). It has its own
   icon, data and saves, so it does not touch other NetHack apps.

The APK is signed with the Android debug key. That is normal for a sideloaded
pre-release, but it is not a Play Store signature.

## Requirements

- 64-bit ARM phone (`arm64-v8a`). It will not install on 32-bit or x86 devices.
- Android 5.0 (API 21) or newer.

## What it is

- The game is EvilHack 0.9.3, with its rules unchanged. See the
  [EvilHack changelog](https://github.com/k21971/EvilHack/blob/master/doc/evilhack-changelog.md)
  and the [NetHackWiki page](https://nethackwiki.com/wiki/EvilHack).
- Android front end: touch screen play (tap the map, on-screen command buttons,
  on-screen keyboard, directional pad), tiled or text display, zoom and pan,
  and a settings screen.
- Saves stay in the app's private folder.
- Dumplogs are written to `Documents/nethack/`. If Android will not let the app
  write there, they go to the app's own folder instead.
- Normal play writes no log file. If the app crashes, it saves that run's log
  to `Downloads/evilhack-log.txt` on Android 10 and newer, or to `nethack.log`
  in the app's external files folder on older Android. After a silent close,
  start the app again once to get the log from the crashed run.

## Reporting a bug or a crash

Please include:

- Phone model and Android version.
- What you did just before the problem.
- A save file that shows the problem, if you can share it.
- `Downloads/evilhack-log.txt` (written after a crash), or the crash text if
  the app shows one.

Screenshots are welcome.

## Build from source

Requirements: a Linux x86_64 host with `make`, `gcc`, `flex`, `bison` and `m4`,
JDK 17, Android SDK with platform 34 and build-tools, Android NDK
26.1.10909125, and Gradle 8.7 (or let the Gradle wrapper fetch its own copy).
Set `JAVA_HOME`, `ANDROID_HOME` and `ANDROID_NDK_HOME`.

```sh
./build-android.sh
```

The APK is written to `sys/android/app/build/outputs/apk/debug/app-debug.apk`.

Layout:

- `sys/android/` — Android app, ForkFront front end, JNI layer and the Android
  makefiles.
- `sys/android/winandroid.c`, `sys/android/androidmain.c` — the C side of the
  front end and JNI bridge.
- `src/`, `include/`, `dat/` — EvilHack game source and data.
- The other modified game files hold the small Android changes to things such
  as file paths, saves, dumplogs and options.

`README.EvilHack.md` is the original EvilHack README. `sys/android/README.md`
holds older build notes from the NetHack-Android front end.

## Credits and license

- EvilHack by k21971 and contributors. The original code and data are under the
  NetHack General Public License; see `dat/license`.
- Android front end based on NetHack-Android and ForkFront by gurrhack and
  contributors.
- EvilHack tileset: the Absurdly Evil 64x64 tileset by u/lemrent
  ([Reddit post](https://www.reddit.com/r/nethack/comments/17pfayp/absurdly_evil_a_64x64_evilhack_tileset_soundpack/)),
  with the floor tile from the Absurd tileset by John Shaw.
- Android port by maraised.

These credits are also in the app under Menu, About, Credits.
