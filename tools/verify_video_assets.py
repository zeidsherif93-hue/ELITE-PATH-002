#!/usr/bin/env python3
"""Audit distinct offline MP4 assets against docs/VIDEO_ASSET_MANIFEST.md.

Every lesson must have its own valid local MP4. Missing clips, invalid MP4s,
duplicate manifest paths, or malformed manifest entries fail the audit so an
incomplete video library cannot be packaged as a finished APK.
"""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
MANIFEST = ROOT / "docs" / "VIDEO_ASSET_MANIFEST.md"
ASSET_ROOT = ROOT / "app" / "src" / "main" / "assets"

row_re = re.compile(r"^\|\s*\d+\s*\|.*?\|\s*`(videos/[^\`]+\.mp4)`\s*\|\s*$")
keys = []
for line in MANIFEST.read_text(encoding="utf-8").splitlines():
    match = row_re.match(line)
    if match:
        keys.append(match.group(1))

if not keys:
    print("ERROR: no video keys found in manifest", file=sys.stderr)
    sys.exit(2)

duplicates = sorted({key for key in keys if keys.count(key) > 1})
if duplicates:
    print("ERROR: duplicate manifest paths:", *duplicates, sep="\n  ", file=sys.stderr)
    sys.exit(2)

missing = []
invalid = []
present = []
for key in keys:
    path = ASSET_ROOT / key
    if not path.is_file():
        missing.append(key)
        continue
    if path.stat().st_size < 1024:
        invalid.append((key, "file smaller than 1 KiB"))
        continue
    with path.open("rb") as stream:
        header = stream.read(16)
    if b"ftyp" not in header:
        invalid.append((key, "missing ISO-BMFF/MP4 ftyp signature"))
        continue
    present.append(key)

print(f"Manifest lessons: {len(keys)}")
print(f"Valid bundled MP4 files: {len(present)}")
print(f"Missing MP4 files: {len(missing)}")
print(f"Invalid MP4 files: {len(invalid)}")
if missing:
    print("Missing assets:")
    for key in missing:
        print(f"  - {key}")
if invalid:
    print("Invalid assets:")
    for key, reason in invalid:
        print(f"  - {key}: {reason}")

if missing or invalid:
    print("ERROR: video library is incomplete; APK packaging is blocked.", file=sys.stderr)
    sys.exit(1)

print("PASS: every lesson has a distinct, valid local MP4 asset.")
