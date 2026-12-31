# JIM exercise demonstrations

## Implementation

JIM bundles exercise-specific looping 3D-rendered animations from OpenReps. The previews are local WebP files (with PNG still-image alternatives), shown in a native Android `ImageView`. They work offline after installation; no runtime API, account, or network request is needed.

These are pre-rendered 3D animation loops, not orbitable GLB models. The source animation is matched by movement name, not by broad muscle category. JIM does not substitute unrelated movements or invent pose cycles.

## Source and license audit

- Source project: https://github.com/murillowelsi/openreps
- Asset branch commit pinned by CI: `24607f40d33efed4be73fa675316bf91b129367c` (`gh-pages`)
- Media license: Creative Commons Attribution 4.0 International (CC BY 4.0).
- License text: https://creativecommons.org/licenses/by/4.0/legalcode
- Upstream media license: `LICENSE-MEDIA` in the pinned source revision.
- Required visible attribution is shown in every JIM exercise preview: “Exercise animations by OpenReps”.

## Catalogue mapping

[`app/exercise-media.txt`](../app/exercise-media.txt) maps each of the 83 JIM exercise IDs to its OpenReps source ID. A unit test checks that every catalogue entry is listed.

## Build and runtime

The Android Actions workflow checks out the pinned OpenReps media revision, copies the mapped WebP/PNG pairs into `app/src/main/assets/media/`, and builds the APK. A CI assertion fails if any mapped WebP or PNG files is missing.

On Android 9 and later JIM plays the WebP loop. When system animations are turned off, or on Android 8, it shows the still PNG.

## Adding exercises

When the JIM catalogue grows, add a line to `app/exercise-media.txt` only after confirming that the source exercise depicts the same movement and that its media license permits APK redistribution. Update the mapping file and the third-party notices together.
