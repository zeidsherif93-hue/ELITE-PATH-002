#!/usr/bin/env python3
"""Fetch selected CC0 bodyweight/mobility demos and map them to matching ELITE PATH lessons."""
from pathlib import Path
import hashlib, json, urllib.request, sys

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "app" / "src" / "main" / "assets" / "videos"
ATTR = ROOT / "docs" / "VIDEO_ATTRIBUTION_AUTO.md"
BASE = "https://raw.githubusercontent.com/namnq/workout-free-videos/v2.0.0/"
UA = "ELITE-PATH-Android-CC0-Video-Importer/1.0"

# Only low-risk bodyweight/mobility/recovery demonstrations are selected.
# Weighted and advanced gym exercises are intentionally excluded.
MAP = {
    "superman": "posterior_chain_support",
    "sit-up": "core_stability",
    "lying-floor-leg-raise": "trunk_control",
    "alternating-lateral-lunge-with-overhead-reach": "lateral_movement",
    "deep-squat-prying": "dynamic_mobility",
    "cradle-walk": "hip_mobility",
    "fire-hydrant-circles": "pelvic_stability",
    "exercise-ball-leg-curl": "hamstring_support",
    "kneeling-posterior-hip-capsule-mobilization": "warmup",
    "it-band-foam-rolling": "cooldown",
}

def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=60) as response:
        return response.read()

def main():
    ASSETS.mkdir(parents=True, exist_ok=True)
    data = json.loads(get(BASE + "data/exercises.json").decode("utf-8"))
    by_slug = {item["slug"]: item for item in data}
    added = 0
    notes = ATTR.read_text(encoding="utf-8") if ATTR.exists() else "# Additional CC0 exercise video attributions\n"
    for slug, lesson_key in MAP.items():
        target = ASSETS / (lesson_key + ".mp4")
        if target.exists():
            continue
        item = by_slug.get(slug)
        if not item:
            print("SKIP missing source metadata:", slug)
            continue
        video = item.get("video") or {}
        path = video.get("path")
        expected = video.get("sha256")
        if not path or not expected:
            print("SKIP incomplete source metadata:", slug)
            continue
        try:
            blob = get(BASE + path)
            digest = hashlib.sha256(blob).hexdigest()
            if digest.lower() != expected.lower():
                raise ValueError("SHA-256 mismatch")
            if len(blob) < 1024 or b"ftyp" not in blob[:32]:
                raise ValueError("not a valid MP4")
            target.write_bytes(blob)
            notes += (
                f"\n## videos/{lesson_key}.mp4\n\n"
                f"- Lesson: {lesson_key}\n"
                f"- Original exercise: {item['name']} ({slug})\n"
                "- Creator: namnq / GymPlan community release\n"
                "- Source: https://github.com/namnq/workout-free-videos/tree/v2.0.0\n"
                "- License: CC0 1.0 Universal (public domain dedication)\n"
                "- License URL: https://creativecommons.org/publicdomain/zero/1.0/\n"
                "- Changes: copied original H.264 MP4 unchanged; SHA-256 verified.\n"
            )
            added += 1
            print(f"ADDED_CC0 {lesson_key} <- {slug}")
        except Exception as exc:
            target.unlink(missing_ok=True)
            print(f"SKIP_CC0 {slug}: {exc}", file=sys.stderr)
    if added:
        ATTR.write_text(notes, encoding="utf-8")
    print(f"CC0 exercise additions: {added}")

if __name__ == "__main__":
    main()
