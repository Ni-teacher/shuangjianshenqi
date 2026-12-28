# DuoKey (双键神器) · Two-key page turner for Android

[English](README.en.md) · [简体中文](README.md)

[![Latest release](https://img.shields.io/github/v/release/Ni-teacher/shuangjianshenqi?label=release&color=4865FC&labelColor=111C34)](https://github.com/Ni-teacher/shuangjianshenqi/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Ni-teacher/shuangjianshenqi/total?label=downloads&color=4865FC&labelColor=111C34)](https://github.com/Ni-teacher/shuangjianshenqi/releases)
[![Stars](https://img.shields.io/github/stars/Ni-teacher/shuangjianshenqi?label=stars&color=4865FC&labelColor=111C34)](https://github.com/Ni-teacher/shuangjianshenqi/stargazers)
[![License](https://img.shields.io/github/license/Ni-teacher/shuangjianshenqi?label=license&color=4865FC&labelColor=111C34)](LICENSE)
![Android 10+](https://img.shields.io/badge/Android-10%2B-4865FC?logo=android&logoColor=white&labelColor=111C34)

**An open-source Android configurator for Bluetooth page turners that act as two-key keyboards.** Flip pages when reading a novel, switch presets and scroll a long article, or bind bookmarks and menus to a double or triple press. Everything stays on your phone — the app declares no INTERNET permission, and has no ads, accounts or telemetry.

<img src="assets/social-preview.png" alt="DuoKey (双键神器): open source, no ads, no INTERNET permission; six local presets; single, double, triple and long press; screenshot-based targets; screen swipes; keyboard shortcuts" width="100%">

> **⬇ [Download the latest APK](https://github.com/Ni-teacher/shuangjianshenqi/releases/latest)**  
> v3.2 · Android 10+ · about 57 KB · MIT license  
> [Release notes](https://github.com/Ni-teacher/shuangjianshenqi/releases/tag/v3.2) · [SHA256SUMS.txt](https://github.com/Ni-teacher/shuangjianshenqi/releases/latest/download/SHA256SUMS.txt) · [User manual (Chinese)](docs/guide.md)

> Notes for v3.2: the installed app label is **双键翻页** and the package id is `local.pager.duo`; the UI and manual are currently in Chinese. The project is called **双键神器（DuoKey）**.

## Real app screens (v3.2)

<table>
<tr>
<td width="42%" align="center" valign="top">
<img src="assets/screenshots/01-key-settings.jpg" width="300" alt="DuoKey v3.2 key settings screen on a phone: the left key is learned as iKeyMouse_KM Consumer Control · F7 / 65; single press is bound to tap-left and double, triple and long press can be configured separately"><br>
<sub><b>Key settings</b>: left key learned as iKeyMouse_KM Consumer Control · F7 / 65; single, double, triple and long press are configured independently</sub>
</td>
<td width="58%" align="center" valign="top">
<img src="assets/screenshots/02-add-step.jpg" width="300" alt="DuoKey v3.2 add-step screen on a phone: screenshot pick, screenshot swipe, keyboard shortcuts, wait, fixed-position tap, custom swipe, scroll up/down 25% and 50%, tap left/right/center, volume, media controls, back, home and block key"><br>
<sub><b>Add a step</b>: screenshot picking and swiping, 25% / 50% scrolling, keyboard shortcuts, media controls, system back and block-key</sub>
</td>
</tr>
</table>

*Actual v3.2 screen captures from a phone (1080 px wide, UI unchanged). The left-key capture is recorded in the [device compatibility log](docs/compatibility.md) (Chinese).*

## What it does

- **One pair of keys, every reading mode.** Each of the two keys supports **single, double, triple and long press** — up to **8 actions per preset**, with **6 independent presets** you can rename and switch on the phone without plugging the remote back into a PC.
- **More than page turns.** Tap the left or right side of the screen, perform custom swipes, scroll up or down by 25% or 50%, trigger media controls, wait, or run multi-step loops. On Android 13+ it can also send keyboard shortcuts such as Ctrl + X over the current input connection, if the target app supports them.
- **Bookmarks and menus at your fingertips.** Pick a target from a screenshot of your reader and bind it to a double or triple press. Re-pick after rotating the screen or hiding a toolbar.
- **Private by construction.** No INTERNET permission, no account, no ads, no analytics. Presets live on the device and screenshot picking only stores coordinates.

## Requirements and installation

1. **Hardware.** Android 10 or newer. Your page turner must emit two distinct ordinary keyboard key events (for example F7 and F8) over Bluetooth. Some models need their vendor PC tool once to switch from touch emulation to keyboard/HID mode. DuoKey does not write firmware or alter the remote.
2. **Install.** Download `DuoKey-3.2.apk` from [Releases](https://github.com/Ni-teacher/shuangjianshenqi/releases/latest), open it on the phone, and pair the page turner in system Bluetooth settings. The launcher label is **双键翻页**. Upgrades over the same signing key install in place.
3. **Teach the keys.** Open the app → key settings → *Learn* for the left key, press it once within 15 seconds; repeat for the right key. (Chinese UI: 「按键配置」→「学习按键」.)
4. **Enable mapping.** Turn on 「手机映射」 and enable the accessibility service 「双键翻页」 when prompted, then switch to your reader. The default is a tap on the left/right side of the screen.

Android 13+ is required for keyboard shortcuts. Tap and swipe targets are relative screen percentages, so real scroll distance depends on the reader. If you only need the fastest page turns, leave double/triple click off: enabling them adds a 400 ms wait to a single click (and enabling triple adds it to a double click). Long press requires holding the external key for at least 500 ms.

## For two-key hardware developers

Use DuoKey as a quick test bed for a two-key macropad or remote: have the hardware send two stable key-down/key-up pairs, then try taps, swipes, media keys, waits, loops and keyboard combos without rebuilding phone-side code. The app is a small pure-Java project with 4 plain-Java test groups (run in GitHub Actions on every push) plus 12 Robolectric simulated-event tests that use a local dependency cache. See [CONTRIBUTING.md](CONTRIBUTING.md) (Chinese) for architecture, build steps and how to add actions.

## Privacy, permissions and stopping

- **Permissions:** the manifest declares only Bluetooth (`BLUETOOTH` up to Android 10 and `BLUETOOTH_CONNECT` for checking a connected device) and the system-bound accessibility service. There is **no `INTERNET` permission**, so there is no network code path, no ads and no telemetry. Reading device status is optional; everyday key mapping needs no nearby-devices grant.
- **Accessibility:** used to observe external key events and perform taps, swipes and key injection. Screenshot coordinate picking runs locally and stores only relative coordinates.
- **Storage:** presets are local; uninstalling or clearing app data removes them.
- **Stopping:** mapping applies to the foreground app. Stop loops before leaving the reader — press volume-down, any bound key, or the red stop button. Turn off or disconnect hardware that repeats keys by itself.
- **Verify the download:** SHA-256 of the v3.2 APK is `59bf33f25c4e1702e06fe775835764dd0d58c009637f872de503e1869f43994f`; its signing certificate SHA-256 is `6cc789fd6867de8e6813d57b7a80f62a58946b56732c848f80946525b2f426fc`. Each release includes `SHA256SUMS.txt`.

## Feedback and contributing

Open an [Issue](https://github.com/Ni-teacher/shuangjianshenqi/issues/new/choose) to report a device, reader or Android version that works or does not. The public recognition sample so far (iKeyMouse_KM left key, F7 / 65) is kept in the [device compatibility log](docs/compatibility.md) (Chinese). Please include the page-turner model, phone model and Android version, reader app, and what you tried; do not post Bluetooth addresses, serial numbers, personal pages or raw diagnostics. Pull requests are welcome. If this tool saves you some tapping, a star helps the next reader find it.

## License

[MIT](LICENSE) © 2026 Ni-teacher · 中文说明见 [README.md](README.md).
