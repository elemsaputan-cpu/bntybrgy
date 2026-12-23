# Bantay Barangay — v1.3 3D character-art integration patch

This patch adds a drop-in PNG asset pipeline to the existing v1.3 project. It does not change game rules, character IDs, levels, or progression. Existing Canvas artwork remains the fallback while new art is being produced.

## 1. Upload the patch to GitHub

1. Open your existing **Bantay Barangay** GitHub repository.
2. Make a backup branch first: **Branch → New branch**, name it `graphics-overhaul`.
3. Extract this patch ZIP on your device/computer.
4. Upload the extracted files/folders into the **repository root** (the same level as `build.sh`, `AndroidManifest.xml`, and `README.md`).
5. When GitHub asks whether to replace files, replace the matching files. The patch intentionally replaces only:
   - `src/com/bantay/barangay/Sprites.java`
   - `src/com/bantay/barangay/GameView.java`
   - `build.sh`
   - `.github/workflows/build.yml`
   and adds the documentation, manifest, and validator. Do not delete the other v1.3 source files.
6. Commit to `graphics-overhaul`, not directly to your main/release branch.

## 2. Add the 3D art files

1. In the repository root, open `assets/characters/manifest.json`. It lists all 46 defenders and 63 monsters with their exact folder names.
2. For each character, upload at least one transparent PNG to its listed folder: `sprite.png` or `frame_00.png`.
3. For animation, add the remaining numbered frames described in `assets/characters/README.md`.
4. Keep the names and numeric ordering in `Game.java` unchanged. Do not add spaces or change capitalization in the folder slug.
5. Run the GitHub Action **Build APK**. The action reports artwork coverage and builds an APK. Missing character art falls back to the original v1.3 drawing, so a successful build alone does **not** mean the overhaul is complete.

## 3. Verify coverage before calling it complete

The workflow runs `python3 tools/validate_character_assets.py`. It reports how many of 109 characters have at least one art file. To make missing art fail the build, change that workflow step to:

```yaml
run: python3 tools/validate_character_assets.py --strict
```

Only enable strict mode after all 109 character folders contain `sprite.png` or `frame_00.png`. For a true full-quality release, also complete the animation frames, inspect all character sprites in-game, and test on an Android device.

## 4. Download the APK

After the workflow completes successfully: open the repository's **Actions** tab → open the latest **Build APK** run → scroll to **Artifacts** → download `BantayBarangay-APK`. The APK is an Actions artifact; it is not automatically published as a GitHub Release.

## 5. Important limits

This patch is the code-side integration and asset specification. It does **not** contain 109 finished 3D character renders. You must add those image files to the listed folders; otherwise the old v1.3 art is intentionally shown for characters with missing files. No claim is made that the full graphics overhaul is complete until all 109 unique designs are supplied, all required screens are visually checked, and the APK is tested.
