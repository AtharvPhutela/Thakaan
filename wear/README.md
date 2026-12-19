# Thakaan watch companion (optional)

Thakaan works on the phone alone. If a worker already wears a Wear OS 3+ watch, this companion adds two things:

- **Wrist pulse:** one median reading every 30 s from samples the sensor rates medium or high accuracy. On the phone it can only **raise** concern (it starts the same sustained-high-resting-rate clock as the chest-pocket pulse). A low wrist reading never clears anything; only a fingertip check does.
- **A second fall signal:** a hard wrist impact followed by a few seconds without big arm movement starts the phone's spoken countdown. The phone's Get-Up Vote and escalation ladder decide everything after that.

The watch talks only to the paired phone over the Wear OS Bluetooth link. It has no internet permission and stores nothing. On the phone, the watch is off until the worker turns on **Settings → Use a watch**.

## Build

The watch app must have the same application id (`com.thakaan`) and signing key as the phone app, or the two cannot talk.

```bash
./gradlew :wear:assembleDebug
adb -s <watch> install -r wear/build/outputs/apk/debug/wear-debug.apk
```

Unit tests: `./gradlew :wear:testDebugUnitTest`.
