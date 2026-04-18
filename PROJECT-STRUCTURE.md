# Project Structure

## Root

- `testng-image-converter/`
  Main assignment project.
  Contains the TestNG automation code, screenshot generator, documentation, and evidence.

- `test image/`
  Sample files used for manual and automated testing.

- `pixelssuite.js`
- `pixelssuite.css`
- `pixelssuite-home.png`
  Reference files captured from the target website for inspection.

- `package.json`
- `package-lock.json`
- `node_modules/`
  Local Playwright setup used for screenshot generation and live UI checks.

## Important paths inside `testng-image-converter`

- `src/test/java/com/pixelssuite/tests/`
  Test case scripts.

- `src/test/java/com/pixelssuite/pages/`
  Page object and reusable UI actions.

- `src/test/java/com/pixelssuite/base/`
  WebDriver setup and screenshot naming logic.

- `scripts/generate-to-jpg-screenshots.js`
  Creates the `TC-001` to `TC-046` screenshot pack.

- `docs/manual-case-screenshots/`
  Generated screenshots for each manual test case.

- `docs/evidence/`
  Additional execution evidence and downloaded output files.
