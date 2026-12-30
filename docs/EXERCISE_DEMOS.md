# JIM exercise demonstrations

## Implementation

JIM bundles exercise-specific looping 3D-rendered animations from OpenReps. The previews are local WebP files (with PNG still-image alternatives), rendered in the existing Android WebView. They work offline after installation; no runtime API, account, or network request is needed. The native Compose screens and original app layout remain unchanged.

These are pre-rendered 3D animation loops, not orbitable GLB models. The source animation is matched by movement name, not by broad muscle category. JIM does not substitute unrelated movements or invent pose cycles.

## Source and license audit

- Source project: https://github.com/murillowelsi/openreps
- Asset branch commit pinned by CI: `24607f40d33efed4be73fa675316bf91b129367c` (`gh-pages`)
- Media license: Creative Commons Attribution 4.0 International (CC BY 4.0).
- License text: https://creativecommons.org/licenses/by/4.0/legalcode
- Upstream media license: `LICENSE-MEDIA` in the pinned source revision.
- Required visible attribution is shown in every JIM exercise preview: “Exercise animations by OpenReps”.

## Verified catalogue mapping

All 19 current JIM exercises have a source animation. CI copies both the 480 px looping WebP and the 480 px still PNG from the pinned OpenReps `media/male/small` and `media/male/still` directories.

| JIM ID | JIM exercise | OpenReps source ID |
|---|---|---|
| `bench` | Barbell Bench Press | `barbell-bench-press` |
| `pushup` | Push-up | `push-ups` |
| `incline_db` | Incline Dumbbell Press | `incline-dumbbell-press` |
| `pullup` | Pull-up | `pullups` |
| `row` | One-arm Dumbbell Row | `one-arm-dumbbell-row` |
| `latpulldown` | Lat Pulldown | `lat-pulldown` |
| `ohp` | Overhead Press | `standing-military-press` |
| `lateral` | Dumbbell Lateral Raise | `side-lateral-raise` |
| `facepull` | Cable Face Pull | `face-pull` |
| `curl` | Dumbbell Curl | `dumbbell-curl` |
| `chinup` | Chin-up | `chin-up` |
| `triceps` | Overhead Triceps Extension | `standing-dumbbell-triceps-extension` |
| `squat` | Goblet Squat | `goblet-squat` |
| `legpress` | Leg Press | `leg-press` |
| `rdl` | Romanian Deadlift | `romanian-deadlift` |
| `bridge` | Glute Bridge | `glute-bridge` |
| `calf` | Standing Calf Raise | `standing-calf-raise` |
| `plank` | Forearm Plank | `plank` |
| `deadbug` | Dead Bug | `dead-bug` |

## Build and runtime

The Android Actions workflow checks out the pinned OpenReps media revision, copies the 19 mapped WebP/PNG pairs into `app/src/main/assets/viewer/media/`, bundles the small offline viewer script, and builds the APK. A CI assertion fails if any of the 19 WebP or PNG files is missing.

The WebView uses AndroidX WebViewAssetLoader and loads only app-bundled assets. When reduced motion is requested by the system, JIM displays the corresponding still PNG instead of the looping WebP.

## Adding exercises

When the JIM catalogue grows, add a mapping only after confirming that the source exercise depicts the same movement and that its media license permits APK redistribution. Update the CI mapping, this table, and the third-party notices together.
