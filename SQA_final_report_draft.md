# SQA Final Report - 2026

**Student Name:** [Your Name]  
**IT Number:** [Your IT Number]  
**Unit:** IT4100 – Software Quality Assurance  
**Semester:** 1  

---

## I. Introduction

### Overview of the system tested
**PixelsSuite** (https://www.pixelssuite.com/) is a comprehensive web-based platform providing a variety of image and document processing tools. Key features include image format conversion (PNG, JPG, WebP), resizing, cropping, compression, OCR (Image to Text), and document conversion. The application is built using a modern React framework, offering a responsive and interactive user experience.

### Purpose and scope of testing
The primary purpose of this testing project is to evaluate the functional correctness, UI consistency, and reliability of the PixelsSuite platform as part of the IT4100 SQA assignment. The scope covers:
- Core image conversion workflows (To JPG, PNG, WebP).
- System-wide tools such as Image Resizer, Compressor, and OCR.
- Edge cases including file size limits (20MB) and unsupported file formats.
- **Excluded:** The 'Transliteration' feature was excluded per assignment requirements.

### Test Plan
- **Objectives:** 
    - Verify that all image conversion features produce valid output files.
    - Ensure the UI is responsive across different viewports (Desktop, Tablet, Mobile).
    - Validate error handling for invalid or oversized file uploads.
- **Testing Methodologies:** 
    - **Manual Testing:** Exploratory testing focused on UI/UX, drag-and-drop interactions, and edge case scenarios.
    - **Automated Testing:** Implementation of a robust Selenium/TestNG framework for regression testing and data-driven validation of multiple format combinations.

### Tools and Technologies Used
- **Automation Tool:** Selenium WebDriver (Java).
- **Test Framework:** TestNG (for test orchestration and data providers).
- **Build Tool:** Apache Maven.
- **Programming Language:** Java 17.
- **Browser:** Google Chrome (with WebDriverManager for automated driver management).
- **Other Utilities:** Apache Commons IO (for file management).

---

## II. Manual Testing Overview
Manual testing was performed to assess the user experience and features that are traditionally difficult to automate perfectly, such as complex drag-and-drop behaviors and visual layout consistency on mobile devices. 

**Defects Found (Manual):**
1. **Drop Zone Visual Feedback:** In some browsers, the drop zone highlight remains active even after a file is dropped, leading to minor user confusion.
2. **Navigation Menu Overlap:** On specific tablet resolutions (768px), the "Image Converter" dropdown occasionally overlaps with the main heading.

---

## III. Automated Testing Overview
### Selected automation tool and reasoning
**Selenium with TestNG** was selected due to its industry-standard status, extensive documentation, and powerful integration with Java. It allows for the creation of a **Page Object Model (POM)** which enhances script maintainability and readability. TestNG’s DataProvider feature was crucial for testing numerous file format combinations efficiently.

### Overview of automated testing
The automated suite consists of 40+ test cases covering:
- **Functional Conversion:** Validating PNG ↔ JPG ↔ WebP transitions.
- **Validation Logic:** Ensuring files over 20MB or invalid formats (PDF) are rejected.
- **Responsive Design:** Using Selenium to resize the browser window and check for horizontal scrollbars or layout breaks.
- **File Integrity:** Verifying that downloaded files have the correct extensions and binary signatures (e.g., JPEG headers).

**Defects Found (Automated):**
1. **GIF Acceptance Defect:** The application accepts GIF files for conversion even though the UI explicitly states only PNG, JPG, and WebP are supported. (Found via `tcAuto006`).
2. **Missing Metadata on OCR:** After uploading a high-resolution image to the OCR page, the "Size" metadata occasionally fails to render before the processing begins.

---

## IV. List of Identified Defects

| ID | Description | Priority | Severity | Status |
|----|-------------|----------|----------|--------|
| BUG-001 | GIF files are accepted despite "Unsupported" claim | Medium | Minor | Open |
| BUG-002 | Drop zone highlight persists after successful upload | Low | Trivial | Open |
| BUG-003 | Navigation menu overlap on tablet view (768px) | Medium | Minor | Open |
| BUG-004 | OCR page metadata delay on large images | Low | Minor | Open |

---

## V. Conclusion
### Summary of Findings
The PixelsSuite application demonstrated high stability for core conversion tasks. The primary conversion engine is robust, handling various image dimensions and formats correctly. Most identified issues were related to UI inconsistencies and minor functional deviations in error handling (e.g., GIF acceptance).

### Comparison on the testing tools used
While Selenium/TestNG provided excellent control over the browser and file system, other members in the group utilized **Playwright** (as mandatory). Playwright offered faster execution speeds and better "auto-waiting" capabilities, whereas Selenium excelled in its mature ecosystem and straightforward Page Object implementation.

### Challenges faced and improvements suggested
- **Challenges:** Interacting with hidden file inputs and simulating drag-and-drop events in a React environment required custom JavaScript execution within the Selenium scripts.
- **Improvements:** Suggest adding explicit error messages when an unsupported file is uploaded, rather than just remaining in a "placeholder" state.

---
**References:**
- Selenium Documentation (https://www.selenium.dev/)
- TestNG Documentation (https://testng.org/)
- PixelsSuite Platform (https://www.pixelssuite.com/)
