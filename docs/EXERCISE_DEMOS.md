# JIM exercise demonstrations

## Direction

Exercise demonstrations use locally bundled, rigged GLB animations rendered by Three.js inside an Android WebView. The viewer is part of the APK and does not fetch scripts, models, fonts, or animation data from the network. The existing Compose screens and theme system remain the product UI; the viewer is only the movement media surface.

A demo is shown only when the asset is mapped to the exact exercise and passes the upstream animation QA. No generic stick figure, guessed pose cycle, unrelated animation, or silently substituted movement is allowed.

## Initial source and license audit

- OpenGym3D: https://github.com/AssiamahS/opengym3d
- Pinned upstream revision: `ea3a60130fdcfb3c4771e44d09f84ebab4ee9bae`
- Its generated human uses the MakeHuman/MPFB2 base model, documented by the upstream asset library as CC0-1.0.
- The push-up motion is sourced from the Mesh2Motion/Quaternius animation pack and documented as CC0-1.0.
- The upstream build pipeline is MIT-licensed. JIM uses it as a build-time source; it is not copied into the Android runtime.
- Upstream asset inventory: https://github.com/AssiamahS/opengym3d/blob/main/assets/ASSET_LIBRARY.json
- Upstream CC0 notice: https://github.com/AssiamahS/opengym3d/tree/main/motions/cc0/mesh2motion

The upstream asset library distinguishes redistributable assets from app-only assets. JIM must preserve that distinction. Mixamo and third-party demo-video captures are not bundled by this pipeline.

## Verified mapping

| JIM exercise ID | 3D asset | Source motion | Distribution |
|---|---|---|---|
| `pushup` | `push_up.glb` | Mesh2Motion `Pushup` clip | CC0-1.0 |

Other catalog entries deliberately show a neutral "3D demo in progress" state until an exercise-specific, redistributable animation is available and verified. The absence of a demo is preferable to teaching incorrect form.

## Build

The Android Actions workflow checks out the pinned OpenGym3D revision, runs its Blender/MPFB2 build for the push-up spec, and places the generated GLB under `app/src/main/assets/viewer/exercises/`. It then bundles Three.js locally and builds the APK. The model is therefore available offline in the installed app.

## Expansion gates

For each new exercise:
1. Identify an exact movement clip or record a new demonstration with permission.
2. Record source, author, license, commercial-use and redistribution status in the asset inventory.
3. Retarget to the same anatomical human rig, preserving any required implement.
4. Run joint, contact, loop and exercise-specific movement QA.
5. Add the JIM exercise-ID mapping only after the GLB passes and the license permits APK redistribution.

Do not map a motion by broad category alone (for example, a generic "pull" clip is not a row, pulldown and curl).
