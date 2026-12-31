# JIM

**JIM — Gym Intelligence & Movement** is an offline-first Android fitness coach for gym, home and calisthenics training.

## Product direction

JIM is designed as a premium training product: deep charcoal surfaces, precise typography, restrained electric-lime accents, anatomical muscle targeting, high-quality exercise demonstrations and a coherent interaction system. It is not a generic workout checklist.

## Features

- **Today:** weekly progress, one-tap workout builder (location, focus, length), swap or remove exercises.
- **Workout:** prefilled reps and weight from your last session, rest timer, undo, resumes if the app is closed.
- **Exercises:** 83 movements with offline animated demos, form cues, search and muscle filters.
- **Muscle map:** rotatable 3D body; tap any of 45 muscles for its name, role and exercises.
- **History:** every set of every workout, with totals.
- Eight colour themes. No account or network needed.

Exercise animations are from OpenReps (CC BY 4.0): [docs/EXERCISE_DEMOS.md](docs/EXERCISE_DEMOS.md), [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). The 3D anatomy is from BodyParts3D (CC BY-SA 2.1 JP).

## Engineering principles

- Native Android with Kotlin and Jetpack Compose.
- Clear feature boundaries and unidirectional UI state.
- Local persistence as the source of truth; no account or network required for core workouts.
- Exercise content is data-driven.
- Exercise previews are visual references, not a substitute for coaching or individualized form assessment.
- Recommendations must be explainable, conservative and editable by the athlete.

## Development

Open the project in Android Studio and run the `:app` configuration. The GitHub Actions workflow builds the debug APK on pushes and pull requests.
