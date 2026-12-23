# Bantay Barangay

A lane-defense game for Android with Filipino folklore and legends from around the world.
10 books of 12 levels, 46 defenders, 63 monsters, Endless Night and a Barangay Hall of trophies.

## Get the APK
1. Open the **Actions** tab of this repository.
2. Open the latest **Build APK** run with a green check.
3. Under **Artifacts**, download **BantayBarangay-APK** and unzip it.
4. Open `BantayBarangay.apk` on your phone and allow installing from that source.

## Developer code
Settings > Developer code: `KAPITAN2026` unlocks every level. `RESTORE` brings back your own progress.

## Files
- `src/` game code (`Game.java` rules, `GameView.java` screens, `Art.java`, `NewArt.java`, `WorldArt.java` characters,
  `Sprites.java` 3D lighting)
- `tools/sounds.py` creates all sounds and music while the app is being built
- `res/drawable/` app icon
- `build.sh` and `.github/workflows/build.yml` build the APK
- `debug.keystore` test signing key, so new versions install over old ones.
  It is for testing only. Do not use it to publish on the Play Store.
