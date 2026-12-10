# ELITE PATH — Verified Video Source Audit

This file records candidate source footage only. A source is not counted as an integrated lesson asset until the exact file is downloaded, transcoded to a supported MP4 format, added under `app/src/main/assets/videos/`, and verified for offline playback in the APK.

## Verified candidates

| Intended lesson key | Source | Creator | License | Suitability / status |
|---|---|---|---|---|
| `change_direction.mp4` | [Young Footballer Performs Illinois Agility Test](https://commons.wikimedia.org/wiki/File:Young_Footballer_Performs_Illinois_Agility_Test_-_ATK_Grassroots_Development_Programme_-_Kolkata_2016-05-24_2962.ogv) | Biswarup Ganguly / gangulybiswarup | CC BY 3.0 (also lists GFDL) | Real youth football agility-test footage; candidate for agility/change-of-direction lesson. Not downloaded or integrated. |
| `interval_endurance.mp4` | [Young Footballers Perform Beep Test](https://commons.wikimedia.org/wiki/File:Young_Footballers_Perform_Beep_Test_-_ATK_Grassroots_Development_Programme_-_Kolkata_20180701132153.webm) | Biswarup Ganguly / gangulybiswarup | CC BY 3.0 (also lists GFDL) | Real football fitness/endurance test footage; candidate for endurance lesson. Original is very large (333.56 MB); a smaller MP4 transcode is listed by Commons. Not downloaded or integrated. |
| `shooting_accuracy.mp4` | [France–Germany training: shooting practice](https://commons.wikimedia.org/wiki/File:Match_de_football_France-Allemagne_-_16_octobre_2018_-_Entra%C3%AEnement_fran%C3%A7ais_aux_tirs_(1).ogv) | Like tears in rain | CC BY-SA 4.0 | Actual shooting-practice footage; candidate for shooting lesson. Not downloaded or integrated. |

## Generic footage — not assigned to a lesson

[Football training.webm](https://commons.wikimedia.org/wiki/File:Football_training.webm), by Anasskoko, is CC BY-SA 4.0, but its page description does not establish a specific drill. It is therefore not assigned to any individual lesson.

## Attribution and compliance

- Preserve creator, source-page URL, exact license URL, and modification notes alongside every integrated asset.
- CC BY assets require appropriate credit and a license link.
- CC BY-SA assets also require attention to the share-alike condition for adaptations.
- Do not assume a clip is appropriate for a lesson based only on its filename or broad subject.
- Do not count a candidate as complete until its MP4 is bundled and playback is verified offline.
- No YouTube footage is copied into the app without explicit permission or a license that permits redistribution.

## Current integration status

- Lesson manifest: 117 distinct video keys.
- Candidate source pages reviewed: 4.
- MP4 assets currently bundled in the latest successful APK: 0.
- Lessons with verified offline video playback: 0.

## Added sources queued in the CI packaging pipeline

These sources have been checked for a redistribution license and mapped to distinct lesson keys. They are **not counted as integrated** until the next Android Actions run completes download, transcode, audit, APK build, and offline playback verification.

| Lesson key | Footage | Creator | License | Current pipeline status |
|---|---|---|---|---|
| `goalkeeper.mp4` | Gomba Lions goal keepers training (8 seconds, 320×240) | Samson Ssemakadde | CC0 1.0 | Download/transcode step added; low native resolution noted. |
| `finishing_accuracy.mp4` | France–Germany training: shooting practice (21 seconds, 1920×1080) | Like tears in rain | CC BY-SA 4.0 | Download/transcode step added; attribution and share-alike notice documented. |

The current workflow packages these two sources plus the previously selected agility clip. A later successful CI run completed the download/transcode step and verified 3 distinct MP4 files against the 117-key manifest; 114 remain missing. The current branch also includes an automated Commons discovery importer that searches each missing lesson for redistributable footage. Its output will only be counted after the CI audit reports the actual bundled total.

