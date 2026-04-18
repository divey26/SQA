# Observed Findings for Viva / Report

Testing date used for these observations: `2026-04-18`

System under test:

- `https://www.pixelssuite.com/convert-to-png`
- `https://www.pixelssuite.com/convert-to-jpg`
- `https://www.pixelssuite.com/convert-to-webp`

## Confirmed working behavior

1. `JPG` uploaded on `To PNG` produced a downloadable `image.png`.
2. `PNG` uploaded on `To JPG` produced a downloadable `image.jpg`.
3. `JPG` uploaded on `To WebP` produced a downloadable `image.webp`.

## Defects / quality issues observed

1. `GIF` acceptance contradicts the UI support message.
Actual behavior:
The page text says `Supported: PNG, JPG, WEBP`, but a valid `.gif` file was accepted on `To PNG`, dimensions were displayed, and a download button appeared.

2. Invalid file validation is weak.
Actual behavior:
For `sample.pdf`, `zero.png`, `over20.png`, and `exact20.png`, the page changed state by showing `Clear`, but it did not display a clear validation error message to explain why the file could not be converted.

3. Size-boundary messaging is unclear.
Actual behavior:
The UI states `Max 20MB`, but neither the `20 MB` file nor the `>20 MB` file produced an explicit boundary warning during the checks performed in this workspace.
