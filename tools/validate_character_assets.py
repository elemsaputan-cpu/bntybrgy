#!/usr/bin/env python3
"""Validate Bantay Barangay 3D character PNG coverage."""
import json, pathlib, sys
root = pathlib.Path(__file__).resolve().parents[1]
manifest = json.loads((root / "assets/characters/manifest.json").read_text(encoding="utf-8"))
missing=[]; found=0
for group in ("defenders", "monsters"):
    for item in manifest[group]:
        d=root / item["directory"]
        files=[d/"sprite.png", d/"frame_00.png"]
        if not any(p.is_file() for p in files): missing.append((group,item["name"],str(d.relative_to(root))))
        else: found += 1
print(f"Character artwork present: {found}/109")
if missing:
    print(f"Missing: {len(missing)}")
    for group,name,path in missing: print(f"  [{group}] {name}: add sprite.png or frame_00.png in {path}")
    if "--strict" in sys.argv: sys.exit(1)
else: print("All 109 characters have at least one artwork file.")
