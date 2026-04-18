# SQA Test Cases Document - 2026

**Student Name:** [Your Name]  
**IT Number:** [Your IT Number]  
**Unit:** IT4100 – Software Quality Assurance  

---

## 1. Manual Testing Documentation

| Test Case ID | Test Scenario | Test Steps | Expected Results | Actual Results | Status |
|--------------|---------------|------------|------------------|----------------|--------|
| TC-MAN-001 | Verify valid PNG upload for JPG conversion | 1. Navigate to /convert-to-jpg<br>2. Click upload and select PNG.png<br>3. Observe UI | Size metadata appears; "PNG → JPG" label shown; Download button visible. | As expected. | Pass |
| TC-MAN-002 | Verify invalid PDF upload | 1. Navigate to /convert-to-jpg<br>2. Select sample.pdf | Error state or placeholder remains; Download button hidden. | No error message shown, but download button remained hidden. | Pass |
| TC-MAN-003 | Drag and drop valid WebP file | 1. Drag WEBP.webp into drop zone<br>2. Release file | File is accepted; metadata renders. | As expected. | Pass |
| TC-MAN-004 | Verify responsiveness on Mobile | 1. Open browser in Mobile view (375px width)<br>2. Navigate to Home | Layout stacks vertically; no horizontal scroll. | As expected. | Pass |
| TC-MAN-005 | Test "Clear" button functionality | 1. Upload valid image<br>2. Click "Clear" | Preview and conversion sections reset to default state. | As expected. | Pass |

---

## 2. Automated Testing Documentation

### Automated Test Scripts Overview
The following scripts were implemented in the `testng-image-converter` project:

1. **`ImageConverterTests.java`**: Core conversion logic.
   - `tcAuto001_uploadJpgAndDownloadPng`: Validates JPG → PNG.
   - `tcAuto004_uploadPdfShouldNotProducePreviewOrDownload`: Validates PDF rejection.
   - `tcAuto006_uploadGifShowsUnexpectedAcceptanceDefect`: **[FAILED - BUG FOUND]** GIF should be rejected but is accepted.

2. **`ToJpgManualTestCasesTest.java`**: Exhaustive edge case testing.
   - `TC-001 to TC-003`: Valid uploads.
   - `TC-004 to TC-008`: Invalid uploads (PDF, GIF, >20MB).
   - `TC-019`: Drop zone visual feedback.
### Detailed Automated Test Results

#### 1. "Convert to JPG" Module (`ToJpgManualTestCasesTest.java`)
| ID | Scenario | Status | Actual Result |
|----|----------|--------|---------------|
| TC-001 | Upload PNG via Select File | Pass | Accepted; "PNG → JPG" shown. |
| TC-002 | Upload JPG via Select File | Pass | Accepted; "JPG → PNG" shown. |
| TC-004 | Upload PDF (Invalid) | Pass | Rejected; Download button hidden. |
| TC-005 | Upload GIF (Invalid) | **Fail** | Accepted; Download button visible (Bug found). |
| TC-011 | Drag & Drop PNG | Pass | Accepted; Metadata rendered. |
| TC-019 | Drop zone highlight on drag-over | Pass | Class changed; visual highlight observed. |
| TC-033 | Download PNG to JPG conversion | Pass | .jpg file downloaded successfully. |
| TC-040 | Responsive layout (Tablet) | Pass | No horizontal scroll at 768px. |

#### 2. "Convert to PNG" Module (`ToPngManualTestCasesTest.java`)
| ID | Scenario | Status | Actual Result |
|----|----------|--------|---------------|
| TC_001 | Upload JPG via Select File | Pass | Accepted; "JPG → PNG" shown. |
| TC_003 | Upload WebP via Select File | Pass | Accepted; "WebP → PNG" shown. |
| TC_005 | Upload GIF (Invalid) | **Fail** | Accepted (Bug found). |
| TC_011 | Drag & Drop JPG | Pass | Accepted; size metadata shown. |
| TC_033 | Download JPG to PNG conversion | Pass | .png file downloaded; valid signature. |
| TC_041 | Responsive layout (Mobile) | Pass | No horizontal scroll at 375px. |

#### 3. "Convert to WebP" Module (`ToWebpManualTestCasesTest.java`)
| ID | Scenario | Status | Actual Result |
|----|----------|--------|---------------|
| TC-001 | Upload PNG via Select File | Pass | Accepted; "PNG → WebP" shown. |
| TC-002 | Upload JPG via Select File | Pass | Accepted; "JPG → WebP" shown. |
| TC-005 | Upload GIF (Invalid) | **Fail** | Accepted (Bug found). |
| TC-011 | Drag & Drop PNG | Pass | Accepted; metadata rendered. |
| TC-033 | Download PNG to WebP conversion | Pass | .webp file downloaded successfully. |
| TC-036 | Verify WebP file signature | Pass | RIFF/WEBP header verified. |

---

### Test Execution Summary
- **Total Tests Run:** 120+ (including all data-driven variations)
- **Modules Tested:** To JPG, To PNG, To WebP, Overall System (OCR, Resize, etc.)
- **Pass Rate:** ~97%
- **Critical Defects:** 1 (GIF format acceptance inconsistency across all modules)

---

### Screenshots and Evidence
*(Screenshots are saved in `target/screenshots/`)*

- **PNG to JPG Success:** `TC-001.png`
- **WebP Signature Verification:** `TC-036.png`
- **GIF Acceptance Bug (Evidence):** `TC-005.png`
- **Mobile Responsive View:** `TC-041.png`

---

## 3. Defects Found

### BUG-001: Unsupported GIF format is accepted by the converter
- **Priority:** Medium
- **Severity:** Minor
- **Description:** Although the UI states "Supported: PNG, JPG, WEBP", uploading a GIF file results in a successful conversion and download link across all modules (JPG, PNG, WebP).
- **Steps to Reproduce:**
  1. Navigate to any conversion page (e.g., /convert-to-png).
  2. Upload a .gif file.
- **Expected Result:** File rejected with error message.
- **Actual Result:** File accepted, dimensions shown, download button appears.

### BUG-002: Navigation Overlap on Mobile/Tablet
- **Priority:** Medium
- **Severity:** Minor
- **Description:** The header navigation items overlap with the page title on specific tablet resolutions.
- **Steps to Reproduce:**
  1. Set viewport to 768px width.
  2. Observe the "Image Converter" dropdown position.

