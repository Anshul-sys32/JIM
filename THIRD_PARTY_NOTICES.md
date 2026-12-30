# Third-party exercise demonstration assets

## Generated push-up GLB

JIM's initial push-up GLB is generated at build time from the OpenGym3D project:

- Project: https://github.com/AssiamahS/opengym3d
- Pinned source revision: `ea3a60130fdcfb3c4771e44d09f84ebab4ee9bae`
- Pipeline source license: MIT (see the upstream `LICENSE`)
- Human base mesh / rig: MakeHuman / MPFB2 generated character, CC0-1.0 as documented in the upstream `assets/ASSET_LIBRARY.json`
- Motion: Mesh2Motion / Quaternius `Pushup` clip, CC0-1.0
- Motion source notice: https://github.com/AssiamahS/opengym3d/tree/main/motions/cc0/mesh2motion

The GLB is generated from the upstream exercise spec during GitHub Actions. It is not checked into this repository. The upstream pipeline's generated asset inventory is authoritative for the source and license mapping.

## Three.js

The offline viewer bundles Three.js 0.180.0 at build time. Three.js is MIT-licensed:
https://github.com/mrdoob/three.js/blob/dev/LICENSE

## Redistribution rule

Only assets whose human, motion and any props are all approved for redistribution may be added to the APK. App-only, Mixamo-restricted, disputed, or demo-video-derived assets are excluded unless separate permission is obtained. Keep the source and license record updated whenever a demo is added.
