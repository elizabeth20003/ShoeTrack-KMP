# Running ShoeTrack on iOS

The iOS app is built with Xcode, which only runs on a Mac. Xcode builds the Kotlin code by calling Gradle, so the first build takes a few minutes.

## What you need

- A Mac with a recent Xcode (tested with Xcode 26) and its iOS platform installed (*Xcode → Settings → Components*).
- A JDK 17 or newer, for example [Eclipse Temurin](https://adoptium.net/).
- An iPhone or iPad running iOS 18.2 or newer, or the iOS Simulator. The simulator needs no Apple account.

## Run it in the simulator

1. Clone the repository and open the iOS project:

   ```
   git clone https://github.com/elizabeth20003/ShoeTrack-KMP.git
   open ShoeTrack-KMP/ShoeTrack/iosApp/iosApp.xcodeproj
   ```

2. At the top of Xcode, pick an **iPhone simulator** as the destination.
3. Press **Run** (▶ or ⌘R). Wait for the Kotlin build to finish.

The simulator has no camera, so choose photos from the gallery.

## Run it on a real iPhone

1. Find your **Team ID**: in Xcode, open *Settings → Accounts*, sign in with your Apple ID, and select your team. The ID is the 10 characters shown next to it. You can also read it in *Signing & Capabilities* after choosing your team.
2. Open `ShoeTrack/iosApp/Configuration/Config.xcconfig` and set it:

   ```
   TEAM_ID=ABCDE12345
   ```

   The bundle identifier is built from it, so every developer gets an identifier of their own.
3. On the iPhone, turn on **Developer Mode** (*Settings → Privacy & Security → Developer Mode*) and restart when asked.
4. Connect the iPhone, select it as the destination in Xcode and press **Run**.
5. The first time, trust your developer profile on the phone: *Settings → General → VPN & Device Management*.
6. Accept the **camera**, **local network** and **notifications** prompts. The local network permission is needed to sync with other devices.

### A free Apple ID expires after 7 days

With a free Apple ID, the app stops opening 7 days after it was installed. Run it from Xcode again to reinstall it. A paid Apple Developer Program account removes this limit.

## Sync on iOS

iOS does not allow the automatic discovery used on Android and desktop, so the iPhone pairs with another device by QR code. See *Syncing two devices* in the [README](README.md#syncing-two-devices).

## Troubleshooting

| Problem | Fix |
| --- | --- |
| `./gradlew: Permission denied` | Run `chmod +x ShoeTrack/gradlew` once. |
| *Signing requires a development team* | Set `TEAM_ID` in `Config.xcconfig` (real iPhone only). |
| *A build only device cannot be used* | Select a simulator or a connected iPhone as the destination, not *Any iOS Device*. |
| The iPhone does not appear as a destination | Unlock it, trust the computer, and enable Developer Mode. |
| Errors about `_sqlite3_*` symbols | Check that `Config.xcconfig` still contains `OTHER_LDFLAGS = $(inherited) -lsqlite3`. |
| The Kotlin build fails right away | Check that a JDK 17 or newer is installed: `java -version`. |
