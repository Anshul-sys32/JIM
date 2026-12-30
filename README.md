# JIM

**JIM — Gym Intelligence & Movement** is an offline-first Android fitness coach for gym, home and calisthenics training.

## Product direction

JIM is designed as a premium training product: deep charcoal surfaces, precise typography, restrained electric-lime accents, anatomical muscle targeting, high-quality exercise demonstrations and a coherent interaction system. It is not a generic workout checklist.

## Planned experience

- Muscle-specific and full-body routine planning.
- Gym, home and calisthenics training modes with equipment-aware exercise selection.
- Exercise library with target/secondary muscles, form cues, breathing, common mistakes and exercise-specific movement demonstrations.
- Offline exercise demonstrations: all 19 catalogue movements have individually matched looping 3D animations bundled in the APK, with still-image alternatives for reduced-motion settings. Animation assets are from OpenReps under CC BY 4.0.
- Demo asset pipeline and licensing rules: [docs/EXERCISE_DEMOS.md](docs/EXERCISE_DEMOS.md) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
- Workout player with set/repetition/weight logging, rest timer and session history.
- Progressive overload recommendations informed by actual performance and recovery.
- Offline-first storage and analytics.

## Engineering principles

- Native Android with Kotlin and Jetpack Compose.
- Clear feature boundaries and unidirectional UI state.
- Local persistence as the source of truth; no account or network required for core workouts.
- Exercise content is data-driven.
- Exercise previews are visual references, not a substitute for coaching or individualized form assessment.
- Recommendations must be explainable, conservative and editable by the athlete.

## Development

Open the project in Android Studio and run the `:app` configuration. The GitHub Actions workflow builds the debug APK on pushes and pull requests.

## Status

The Android foundation includes offline exercise demonstrations for every current catalogue entry. CI downloads a pinned OpenReps media revision and bundles the 19 exact exercise matches into the APK.
