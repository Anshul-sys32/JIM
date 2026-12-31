# Third-party notices

## OpenReps exercise animations and images

JIM includes 83 exercise-specific animation previews from the OpenReps project:

- Project: https://github.com/murillowelsi/openreps
- Source media revision: `24607f40d33efed4be73fa675316bf91b129367c` (`gh-pages` branch)
- Media source paths: `media/male/small/*.webp` and `media/male/still/*.png`
- License: Creative Commons Attribution 4.0 International (CC BY 4.0).
- Full license: https://creativecommons.org/licenses/by/4.0/legalcode
- Upstream license file: `LICENSE-MEDIA` at the pinned revision.
- Attribution: “Exercise animations by OpenReps” (also displayed in the exercise preview in JIM).

The animation files are redistributed in the APK under the same CC BY 4.0 terms. The mapping from JIM exercise IDs to OpenReps source IDs is documented in [app/exercise-media.txt](app/exercise-media.txt).

## BodyParts3D anatomy model

`app/src/main/assets/body/body.bin` is adapted from BodyParts3D, (c) The Database Center for Life Science, licensed under CC Attribution-Share Alike 2.1 Japan: https://creativecommons.org/licenses/by-sa/2.1/jp/deed.en

- STL files obtained from https://github.com/Kevin-Mattheus-Moerman/BodyParts3D (BodyParts3D 3.0).
- Changes: selected muscles and bones, merged left and right, simplified, rescaled and re-encoded by `tools/build_body_model.py`.
- The adapted model file is shared under the same licence. The credit is shown on the Muscle map screen.

## License integrity

The OpenReps code and media have separate licenses upstream. JIM redistributes only the media assets under the media-specific CC BY 4.0 license and does not relicense those assets.
