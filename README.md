# LocalShare Lite

Light edition of [LocalShare](https://github.com/DEMONGODhub/local_share) for 4 GB phones with weak processors (e.g. Vivo Y21). Package `com.localshare.lite`, installs next to the full app.

- Plain Android Views, no Compose, no libraries (zero dependencies).
- Same Java server and guest web page as the full app. `lite/src/main/java/com/localshare/app/server` and `lite/src/main/assets/web` are copies of the full app's; refresh them when the full app changes (`SafFileSource.kt` too).
- One shared folder, Low RAM mode on by default, games off.
- Screens: Home (start/stop, address, password, folder), Files (browse, search, sort, rename, delete, copy link, upload), Settings.

Build: open in Android Studio and run `lite`, or `./gradlew :lite:assembleDebug`.
Look and flow: `prototype/index.html`. Plan: `PLAN.md`.

Status: 0.1.0, not yet compiled.
