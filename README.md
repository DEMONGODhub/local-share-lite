<h1 align="center">LocalShare Lite</h1>
<p align="center"><b>v0.2.0</b> · Share a phone folder on your Wi-Fi, built for 4 GB phones with weak processors.</p>

LocalShare Lite is the light edition of [LocalShare](https://github.com/DEMONGODhub/local_share). It turns a folder on your phone into a website that any browser on the same Wi-Fi can open. No internet, no cloud, no account.

It is made for phones like the Vivo Y21: plain Android Views, no Compose and no libraries, so it starts fast and uses little memory. It installs next to the full app (`com.localshare.lite`).

## What it does

| Screen | What you can do |
|---|---|
| **Home** | Start and stop sharing, see the address, copy the link, add several folders, stop sharing one |
| **Files** | Browse the folder, search, sort by name, size or type, rename, delete, copy a link, upload several files at once |
| **People** | See who is connected, let new devices in or deny them, kick someone out |
| **Settings** | Low RAM mode, guests can upload, ask before joining, password, port |

- Sharing keeps running with the screen off. The notification has a Stop button.
- Guests open the address in any browser and get the same web page as the full app (files, video and music players, PDF and document viewers, chat, send inbox).
- Low RAM mode is on by default: at most 3 guests at a time and lighter work. Games are off.
- A name clash on upload adds "(1)" instead of overwriting.

## How to use

1. Install the app and open it.
2. On **Home**, tap **Add folder** and pick a folder to share. Add as many as you like.
3. Tap **Start sharing**.
4. On another device on the same Wi-Fi, open the address shown on Home.

## Look

Flat dark grey, thin outlines, all-caps monospace text, one red accent, used only for what is selected or active. No shadows, images or animation, so every screen is cheap to draw. You can try the design in a browser: open [`prototype/index.html`](prototype/index.html).

## Build

Open the folder in Android Studio and run the `lite` configuration, or:

```
./gradlew :lite:assembleDebug
```

Requirements: Android 5.0+ (minSdk 21), JDK 17.

## Project layout

- `lite/src/main/java/com/localshare/lite`: the app (`Lite.kt` state and server, `LiteService.kt` background sharing, `LiteActivity.kt` the three screens)
- `lite/src/main/java/com/localshare/app`: `SafFileSource.kt` and the Java server, copied from the full app
- `lite/src/main/assets/web`: the guest web page, copied from the full app
- `PLAN.md`: the plan and open decisions
- `prototype/`: clickable HTML prototype

When the full app's server or web page changes, copy those folders over again.

## Status

Version 0.2.0 has not been compiled yet. Start sharing now starts the server straight away and shows the reason on Home if it cannot. If Gradle shows errors on the first build, please open an issue with the message.

## Licence

See [LICENSE](LICENSE) and [NOTICE.md](NOTICE.md).
