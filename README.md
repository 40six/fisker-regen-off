# Regen Off (Fisker Ocean)

A tiny companion app for the **Fisker Ocean** head unit that sets your
**regenerative-braking level and keeps it there across restarts**.

By default the car wakes up with regen on **High**. This app applies your chosen
level (Off/Low, Normal, or High) **right away and automatically every time the
car starts**, so you don't have to change it each drive.

> Unofficial. Not affiliated with, endorsed by, or supported by Fisker Inc.
> Use at your own risk. It only changes the same regen setting the car already
> offers you.

## How it works

The Ocean's head unit (Android) exposes regen as a vendor VHAL property
`FISKER_BUS1_ICC_REGENLVL` (id `557843914` / `0x214005ca`, `0`=Off/Low,
`1`=Normal, `2`=High). This app does not write it directly (that needs a
system permission). Instead it sends a one-line command to the **Driftwood
bridge** on `127.0.0.1:8899`, and the bridge performs the privileged write.
So the app itself needs only the `INTERNET` permission plus
`RECEIVE_BOOT_COMPLETED` to re-apply at startup.

```
App ->  SETI 557843914 0  ->  Driftwood bridge (system)  ->  VHAL  ->  VCU
```

At boot a foreground service waits for the bridge to come up, then applies the
saved level a few times over ~30 s to beat the startup reset, then stops.

## Requirements

- A Fisker Ocean with the Android head unit (tested on MY23, firmware R9.3.7).
- **Driftwood** installed and running, with its bridge enabled (this app talks
  to that bridge; it does nothing on its own).

## Install (from the car, via Driftwood)

This is the easiest way - no USB drive needed. Do it in **Park**.

1. In **Driftwood**, go to **Settings -> Software -> Developer Options** and tap **Open**.
2. Tap **Open Developer Tools**, then scroll down to **"Install an app."**
3. In the **Download Link** field, paste:
   ```
   https://github.com/40six/fisker-regen-off/releases/latest/download/RegenOff.apk
   ```
4. Tap **Download and install**. A download dialog appears in the top-right of
   the screen - tap it once the download finishes.
5. Android will ask to install the app - tap **Install**.
6. Open **Regen Off** from Driftwood's apps screen and tap your preferred level.
   Your choice is applied now and saved as the start default.

> **Open the app once after installing.** Android will not let a freshly
> installed app auto-start at boot until you have opened it at least once.

## Required: make Driftwood the home screen

**This step is essential.** Fisker's launcher continuously forces regen back to
**High**, and it will override this app and win. Regen will only stay where you
set it once Driftwood - not Fisker's launcher - is the home screen.

1. In **Driftwood**, go to **Settings -> Software** and tap **Open** on **Fisker's Launcher**.
2. At the bottom, tap **"Make Driftwood the home screen."**
3. If you get an error like **"Android kept the old home screen..."**, tap
   **"Pick it myself"**, then tap **Home App** and select **Driftwood**.
4. Go back to the home screen, then **reset the head unit**: hold the two inner
   steering-wheel buttons until the ICC restarts.

### Verify it stuck

After the reset, open **Developer Tools -> Car Data (VHAL)**, filter by
**regen**, and tap **`BUS1_VCU_REGENLVLFB`**. It should read the level you
picked:

| Value | Regen level |
|-------|-------------|
| `0`   | Off / Low   |
| `1`   | Normal / Medium |
| `2`   | High        |

> Trade-off: with Driftwood as the home screen, Fisker's launcher UI (including
> its on-screen regen/drive-mode indicator) is no longer shown. The step is
> reversible - set Fisker's launcher back as the home screen to undo it.

## Build

Standard Android/Gradle project, no AndroidX, no third-party dependencies.

```
./gradlew assembleRelease     # app/build/outputs/apk/release/app-release-unsigned.apk
```

Then zipalign + sign with your own key (`apksigner`).

## Safety

- Regen level is a normal, user-selectable setting; this app only changes that.
- It makes no change while driving beyond what you'd get by picking the level
  on the car's own screen.
- First-time setup and testing should be done in **Park**.

## License

MIT. See [LICENSE](LICENSE).
