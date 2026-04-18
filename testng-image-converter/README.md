# PixelsSuite Image Converter Automation

This project contains a `Selenium + TestNG` automation suite for the `PixelsSuite` image converter component:

- `To PNG`
- `To JPG`
- `To WebP`

It uses the shared sample files already available in the parent workspace under `test image/`.

This workspace also includes a `To JPG` manual-regression automation pack that maps the spreadsheet cases `TC-001` to `TC-046`.

## Covered automated scenarios

1. Upload valid `JPG` on `To PNG` and verify `.png` download.
2. Upload valid `PNG` on `To JPG` and verify `.jpg` download.
3. Upload valid `JPG` on `To WebP` and verify `.webp` download.
4. Upload unsupported `PDF` and confirm no downloadable conversion is created.
5. Upload zero-byte image and confirm no downloadable conversion is created.
6. Record the current production defect where `GIF` is accepted although the UI says only `PNG, JPG, WEBP` are supported.

## Project structure

- `pom.xml`: Maven dependencies and Surefire configuration
- `testng.xml`: TestNG suite file
- `src/test/java/com/pixelssuite/base`: driver setup and screenshot capture
- `src/test/java/com/pixelssuite/pages`: page object for the image converter
- `src/test/java/com/pixelssuite/tests`: TestNG test cases
- `scripts/generate-to-jpg-screenshots.js`: Playwright evidence generator for the manual `To JPG` cases

## How to run

Prerequisites:

- Java 17+
- Maven 3.9+
- Google Chrome installed

Command:

```bash
mvn clean test
```

## Generated evidence

After execution, Maven will store artifacts under:

- `target/screenshots`
- `target/downloads`
- `target/surefire-reports`

Static evidence already captured from live checks in this workspace is available under:

- `docs/evidence`
- `docs/manual-case-screenshots`

## To generate the `TC-ID` screenshot pack

```bash
node scripts/generate-to-jpg-screenshots.js
```

This creates `TC-001.png` through `TC-046.png` inside `docs/manual-case-screenshots`.

## Note about this machine

The code was prepared in this workspace, but `Java` and `Maven` were not available in the current non-admin shell, so the `TestNG` suite could not be executed locally from here.
