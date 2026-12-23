# Character artwork drop-in format

Place transparent PNGs in the exact folders listed in `manifest.json`. This project has **46 defenders and 63 monsters**. Do not rename the existing game characters or change their numeric order.

## Required minimum

For every character, add at least one file:

- `sprite.png` — single static render; or
- `frame_00.png` — first frame of an animated set.

## Animation frame names

- Defenders: `frame_00.png`–`frame_08.png`. Frames 00–05 are idle, 06–07 are action, and 08 is blink.
- Monsters: `frame_00.png`–`frame_07.png`.

The renderer checks the matching numbered frame first, then `sprite.png`. If neither exists, the original v1.3 Canvas art is shown. Missing assets therefore do not crash the game, but the release is not considered a complete overhaul until all 109 characters have art.

## Image requirements

- PNG with transparent background (RGBA).
- Canvas: **160 × 152 px** for every defender and monster except Bakunawa, which uses **220 × 152 px**. This matches the existing renderer's character footprint.
- Center the character with transparent padding; keep scale, camera, and foot/ground anchor consistent across its frames.
- No baked-in ground shadow extending outside the character footprint; no text, labels, borders, or UI.
- Use genuinely distinct, individually designed 3D renders, not recolors of one base model.
- Keep all frames for one character visually consistent (same model, materials, camera, and lighting).

A single `sprite.png` is accepted for early integration, but full animation requires the numbered frames. The asset loader uses the same static image for every animation pose if only `sprite.png` is present.
