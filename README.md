# Bantay Barangay

A lane-defense game for Android with Filipino folklore monsters. 5 books of 12 levels, plus Endless Night.

## Get the APK
1. Open the **Actions** tab of this repository.
2. Open the latest **Build APK** run with a green check.
3. Under **Artifacts**, download **BantayBarangay-APK** and unzip it.
4. Open `BantayBarangay.apk` on your phone and allow installing from that source.

## How to play
- Tap a defender card, then tap a tile to place it.
- Tap rice grains to collect palay (they also collect themselves after a few seconds).
- Each lane has one carabao that saves you once.

## Files
- `src/` game code (`Game.java` rules, `Art.java` characters, `GameView.java` screens)
- `res/` app icon and sounds (`res/raw`)
- `build.sh` and `.github/workflows/build.yml` build the APK
- `debug.keystore` test signing key, so new versions install over old ones.
  It is for testing only. Do not use it to publish on the Play Store.
