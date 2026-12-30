# JIM

**JIM — Gym Intelligence & Movement** is an offline-first Android fitness coach for gym, home and calisthenics training.

## Product direction

JIM is designed as a premium training product: deep charcoal surfaces, precise typography, restrained electric-lime accents, anatomical muscle targeting, high-quality exercise demonstrations and a coherent interaction system. It is not a generic workout checklist.

## Planned experience

- Muscle-specific and full-body routine planning.
- Gym, home and calisthenics training modes with equipment-aware exercise selection.
- Exercise library with target/secondary muscles, form cues, breathing, common mistakes and exercise-specific movement demonstrations.
- Offline 3D demonstration viewer: the first verified, redistributable anatomical animation is the push-up. Unsupported movements are clearly marked rather than shown with misleading placeholder motion.
- Demo asset pipeline and licensing rules: [docs/EXERCISE_DEMOS.md](docs/EXERCISE_DEMOS.md) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
- Workout player with set/repetition/weight logging, rest timer and session history.
- Progressive overload recommendations informed by actual performance and recovery.
- Offline-first storage and analytics.

## Engineering principles

- Native Android with Kotlin and Jetpack Compose.
- Clear feature boundaries and unidirectional UI state.
- Local persistence as the source of truth; no account or network required for core workouts.
- Exercise content is data-driven.
- Never represent a static picture or decorative animation as a biomechanically accurate exercise demonstration.
- Recommendations must be explainable, conservative and editable by the athlete.

## Development

Open the project in Android Studio and run the `:app` configuration. The GitHub Actions workflow builds the debug APK on pushes and pull requests.

## Status

The Android foundation and offline 3D viewer integration are in progress. The initial push-up GLB is generated from a pinned, license-audited OpenGym3D pipeline during CI. Exercise demonstrations are enabled individually only after their motion and redistribution rights are verified.
