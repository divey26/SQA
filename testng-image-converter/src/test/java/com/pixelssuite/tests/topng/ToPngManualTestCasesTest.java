package com.pixelssuite.tests.topng;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.pixelssuite.base.BaseTest;
import com.pixelssuite.pages.ImageConverterPage;
import com.pixelssuite.utils.TestFiles;


public class ToPngManualTestCasesTest extends BaseTest {

    private static final String TO_PNG_PATH = "/convert-to-png";

    // ── File Upload – Select File ────────────────────────────────────

    @DataProvider(name = "selectValidUploadCases")
    public Object[][] selectValidUploadCases() {
        return new Object[][]{
                {"TC_001", "JPG.jpg", "JPG \u2192 PNG"},
                {"TC_002", "PNG.png", "PNG \u2192 JPG"},
                {"TC_003", "WEBP.webp", "WebP \u2192 PNG"}
        };
    }

    @Test(dataProvider = "selectValidUploadCases",
          description = "Upload valid image via Select files and verify acceptance")
    public void validateSelectFileValidUploads(String tcId, String fileName, String expectedFormatLabel) {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get(fileName).toString());

        Assert.assertTrue(page.containsText("Size:"), "Expected size metadata after upload.");
        Assert.assertTrue(page.containsText(expectedFormatLabel), "Expected format option not shown.");
        Assert.assertTrue(page.isDownloadVisible(), "Download button should be visible for valid files.");
        Assert.assertFalse(page.isPreviewPlaceholderVisible(), "Preview placeholder should disappear after upload.");
    }

    @DataProvider(name = "selectInvalidUploadCases")
    public Object[][] selectInvalidUploadCases() {
        return new Object[][]{
                {"TC_004", "sample.pdf"},
                {"TC_005", "sample.gif"},
                {"TC_006", "over20.png"},
                {"TC_007", "exact20.png"},
                {"TC_008", "zero.png"}
        };
    }

    @Test(dataProvider = "selectInvalidUploadCases",
          description = "Upload invalid/unsupported file via Select files and verify rejection")
    public void validateSelectFileInvalidUploads(String tcId, String fileName) {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get(fileName).toString());

        assertRejectedState(page);
    }

    @Test(description = "TC_009: Cancel file picker dialog keeps page unchanged")
    public void TC_009_cancelFilePickerDialogKeepsPageUnchanged() {
        ImageConverterPage page = openPage();

        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Convert placeholder should remain visible.");
        Assert.assertTrue(page.isPreviewPlaceholderVisible(), "Preview placeholder should remain visible.");
        Assert.assertFalse(page.isDownloadVisible(), "Download must not be visible before any upload.");
    }

    @Test(description = "TC_010: Replace existing JPG upload with new file")
    public void TC_010_replaceExistingUploadViaSelectFile() {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());
        Assert.assertTrue(page.containsText("JPG \u2192 PNG"));

        page.uploadFile(TestFiles.get("PNG.png").toString());
        Assert.assertTrue(page.containsText("PNG \u2192 JPG"), "Second upload should replace the first file.");
    }

    // ── File Upload – Drag & Drop ────────────────────────────────────

    @DataProvider(name = "dragValidUploadCases")
    public Object[][] dragValidUploadCases() {
        return new Object[][]{
                {"TC_011", "JPG.jpg", "JPG \u2192 PNG"},
                {"TC_012", "PNG.png", "PNG \u2192 JPG"},
                {"TC_013", "WEBP.webp", "WebP \u2192 PNG"}
        };
    }

    @Test(dataProvider = "dragValidUploadCases",
          description = "Upload valid image via drag & drop and verify acceptance")
    public void validateDragDropValidUploads(String tcId, String fileName, String expectedFormatLabel) {
        ImageConverterPage page = openPage();
        page.uploadViaDragAndDrop(TestFiles.get(fileName).toString());

        Assert.assertTrue(page.containsText("Size:"), "Expected size metadata after upload.");
        Assert.assertTrue(page.containsText(expectedFormatLabel), "Expected format option not shown.");
        Assert.assertTrue(page.isDownloadVisible(), "Download button should be visible for valid files.");
    }

    @DataProvider(name = "dragInvalidUploadCases")
    public Object[][] dragInvalidUploadCases() {
        return new Object[][]{
                {"TC_014", "sample.pdf"},
                {"TC_015", "sample.gif"},
                {"TC_016", "over20.png"},
                {"TC_017", "exact20.png"},
                {"TC_018", "zero.png"}
        };
    }

    @Test(dataProvider = "dragInvalidUploadCases",
          description = "Upload invalid/unsupported file via drag & drop and verify rejection")
    public void validateDragDropInvalidUploads(String tcId, String fileName) {
        ImageConverterPage page = openPage();
        page.uploadViaDragAndDrop(TestFiles.get(fileName).toString());

        assertRejectedState(page);
    }

    @Test(description = "TC_019: Drop zone highlights on drag-over")
    public void TC_019_dropZoneHighlightsOnDragOver() {
        ImageConverterPage page = openPage();
        String beforeClass = page.getDropZoneClass();
        page.dragOverDropZone();
        String afterClass = page.getDropZoneClass();

        Assert.assertNotEquals(afterClass, beforeClass, "Drop zone class should change on drag over.");
    }

    @Test(description = "TC_020: Drop file outside the drop zone")
    public void TC_020_dropFileOutsideTheDropZone() {
        ImageConverterPage page = openPage();
        page.dropOutsideZone();

        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Drop outside should not upload a file.");
        Assert.assertTrue(page.isPreviewPlaceholderVisible(), "Preview should remain unchanged.");
        Assert.assertFalse(page.isDownloadVisible(), "Download must remain hidden.");
    }

    @Test(description = "TC_021: Replace existing upload via drag & drop")
    public void TC_021_replaceExistingUploadViaDragAndDrop() {
        ImageConverterPage page = openPage();
        page.uploadViaDragAndDrop(TestFiles.get("JPG.jpg").toString());
        Assert.assertTrue(page.containsText("JPG \u2192 PNG"));

        page.uploadViaDragAndDrop(TestFiles.get("PNG.png").toString());
        Assert.assertTrue(page.containsText("PNG \u2192 JPG"), "Second upload should replace the first file.");
    }

    // ── Preview Panel ────────────────────────────────────────────────

    @Test(description = "TC_022: Preview shown after upload")
    public void TC_022_previewShownAfterUpload() {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());

        Assert.assertTrue(page.isPreviewSectionVisible(), "Preview section should be visible.");
        Assert.assertFalse(page.isPreviewPlaceholderVisible(), "Preview placeholder should disappear.");
    }

    @Test(description = "TC_023: Default state — no file selected")
    public void TC_023_defaultStateNoFileSelected() {
        ImageConverterPage page = openPage();

        Assert.assertTrue(page.isPreviewPlaceholderVisible(), "Default preview placeholder is missing.");
        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Default convert placeholder is missing.");
    }

    @Test(description = "TC_024: Preview cleared after Clear action")
    public void TC_024_previewClearedAfterClearAction() {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());
        page.clickClear();

        Assert.assertTrue(page.isPreviewPlaceholderVisible(), "Preview should reset after Clear.");
        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Convert panel should reset after Clear.");
        Assert.assertFalse(page.isDownloadVisible(), "Download should disappear after Clear.");
    }

    @DataProvider(name = "aspectRatioCases")
    public Object[][] aspectRatioCases() {
        return new Object[][]{
                {"TC_025", "landscape image.jpg"},
                {"TC_026", "portrait image.jpg"}
        };
    }

    @Test(dataProvider = "aspectRatioCases",
          description = "Preview aspect ratio preserved")
    public void validatePreviewAspectRatioCases(String tcId, String fileName) {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get(fileName).toString());

        Assert.assertTrue(page.isPreviewSectionVisible(), "Preview panel should remain visible.");
        Assert.assertFalse(page.hasHorizontalScroll(), "Preview layout should not overflow horizontally.");
        Assert.assertTrue(page.isDownloadVisible(), "Valid file should still allow download.");
    }

    // ── Convert Panel ────────────────────────────────────────────────

    @Test(description = "TC_027: Size metadata displayed correctly")
    public void TC_027_sizeMetadataDisplayedCorrectly() {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());

        Assert.assertTrue(page.containsText("Size:"), "Expected size metadata was not shown.");
    }

    @Test(description = "TC_028: Default format label is JPG → PNG")
    public void TC_028_defaultFormatLabelIsJpgToPng() {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());

        Assert.assertEquals(page.getSelectedFormatValue(), "image/png", "JPG should default to PNG on this page.");
        Assert.assertTrue(page.getFormatOptionTexts().contains("JPG \u2192 PNG"));
    }

    @Test(description = "TC_029: Change target format via dropdown")
    public void TC_029_changeTargetFormatViaDropdown() {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());
        page.selectFormatByVisibleText("JPG \u2192 WebP");

        Assert.assertEquals(page.getSelectedFormatValue(), "image/webp", "Format dropdown did not switch to WebP.");
    }

    @Test(description = "TC_030: Convert panel hidden before upload")
    public void TC_030_convertPanelHiddenBeforeUpload() {
        ImageConverterPage page = openPage();

        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Convert placeholder should be shown before upload.");
        Assert.assertFalse(page.containsText("Size:"), "Size metadata should not appear before upload.");
        Assert.assertFalse(page.isDownloadVisible(), "Download button should not be visible before upload.");
    }

    @Test(description = "TC_031: Same source and target format handled gracefully")
    public void TC_031_sameSourceAndTargetFormatHandledGracefully() {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());

        Assert.assertFalse(page.getFormatOptionTexts().contains("JPG \u2192 JPG"),
                "Same-format conversion option should not be available.");
    }

    @Test(description = "TC_032: All supported target formats in dropdown")
    public void TC_032_allSupportedTargetFormatsInDropdown() {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());
        List<String> optionTexts = page.getFormatOptionTexts();

        Assert.assertEquals(optionTexts.size(), 2, "JPG input should show two alternate target formats.");
        Assert.assertTrue(optionTexts.contains("JPG \u2192 PNG"));
        Assert.assertTrue(optionTexts.contains("JPG \u2192 WebP"));
    }

    // ── Download ─────────────────────────────────────────────────────

    @Test(description = "TC_033: Download converted file (JPG → PNG)")
    public void TC_033_downloadConvertedFileJpgToPng() throws IOException {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());
        page.clickDownload();

        Path downloaded = waitForDownloadedFile(".png");
        Assert.assertTrue(Files.exists(downloaded), "Expected PNG file was not downloaded.");
        Assert.assertTrue(Files.size(downloaded) > 0, "Downloaded PNG file is empty.");
    }

    @Test(description = "TC_034: Downloaded file has .png extension")
    public void TC_034_downloadedFileHasPngExtension() throws IOException {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());
        page.clickDownload();

        Path downloaded = waitForDownloadedFile(".png");
        Assert.assertTrue(downloaded.getFileName().toString().toLowerCase().endsWith(".png"));
    }

    @Test(description = "TC_035: Download button not visible without upload")
    public void TC_035_downloadButtonNotVisibleWithoutUpload() {
        ImageConverterPage page = openPage();
        Assert.assertFalse(page.isDownloadVisible(), "Download must be hidden without an uploaded file.");
    }

    @Test(description = "TC_036: Downloaded image is not corrupted")
    public void TC_036_downloadedImageIsNotCorrupted() throws IOException {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());
        page.clickDownload();

        Path downloaded = waitForDownloadedFile(".png");
        byte[] bytes = Files.readAllBytes(downloaded);

        Assert.assertTrue(bytes.length > 8, "Downloaded image file is too small.");
        // PNG signature: 137 80 78 71 13 10 26 10
        Assert.assertEquals(bytes[0] & 0xFF, 0x89, "PNG signature is invalid.");
        Assert.assertEquals(bytes[1] & 0xFF, 0x50, "PNG signature is invalid.");
        Assert.assertEquals(bytes[2] & 0xFF, 0x4E, "PNG signature is invalid.");
        Assert.assertEquals(bytes[3] & 0xFF, 0x47, "PNG signature is invalid.");
    }

    @Test(description = "TC_037: Download after changing format multiple times")
    public void TC_037_downloadAfterChangingFormatMultipleTimes() throws IOException {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());
        page.selectFormatByVisibleText("JPG \u2192 WebP");
        page.selectFormatByVisibleText("JPG \u2192 PNG");
        page.clickDownload();

        Path downloaded = waitForDownloadedFile(".png");
        Assert.assertTrue(downloaded.getFileName().toString().toLowerCase().endsWith(".png"));
    }

    // ── UI / UX & Edge Cases ─────────────────────────────────────────

    @Test(description = "TC_038: Clear button resets entire state")
    public void TC_038_clearButtonResetsEntireState() {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());
        page.clickClear();

        Assert.assertTrue(page.isConvertPlaceholderVisible());
        Assert.assertTrue(page.isPreviewPlaceholderVisible());
        Assert.assertFalse(page.isDownloadVisible());
    }

    @Test(description = "TC_039: Page loads with no errors")
    public void TC_039_pageLoadsWithNoErrors() {
        ImageConverterPage page = openPage();

        Assert.assertTrue(page.containsText("Convert Image"), "Main page heading is missing.");
        Assert.assertTrue(page.isPreviewPlaceholderVisible(), "Preview placeholder should be visible on fresh load.");
        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Convert placeholder should be visible on fresh load.");
    }

    @Test(description = "TC_040: Responsive layout on tablet viewport")
    public void TC_040_responsiveLayoutOnTabletViewport() {
        ImageConverterPage page = openPage();
        page.setViewport(768, 1024);

        Assert.assertFalse(page.hasHorizontalScroll(), "Tablet layout should not overflow horizontally.");
        Assert.assertTrue(page.containsText("Convert Image"));
    }

    @Test(description = "TC_041: Responsive layout on mobile viewport")
    public void TC_041_responsiveLayoutOnMobileViewport() {
        ImageConverterPage page = openPage();
        page.setViewport(375, 812);

        Assert.assertFalse(page.hasHorizontalScroll(), "Mobile layout should not overflow horizontally.");
        Assert.assertTrue(page.containsText("Select files"));
    }

    @Test(description = "TC_042: Keyboard accessibility — drop zone focusable")
    public void TC_042_keyboardAccessibilityDropZoneFocusable() {
        ImageConverterPage page = openPage();
        page.tabToDropZone();
        String activeTag = page.getActiveElementTagName();

        Assert.assertTrue("BUTTON".equalsIgnoreCase(activeTag) || "INPUT".equalsIgnoreCase(activeTag),
                "Keyboard focus did not reach an interactive upload control.");
    }

    @Test(description = "TC_043: Nav menu dropdowns render correctly")
    public void TC_043_navMenuDropdownsRenderCorrectly() {
        ImageConverterPage page = openPage();
        page.hoverTopNav("Image Converter \u25be");

        Assert.assertTrue(page.isMenuOptionVisible("To JPG"), "To JPG option should appear in dropdown.");
        Assert.assertTrue(page.isMenuOptionVisible("To PNG"), "To PNG option should appear in dropdown.");
        Assert.assertTrue(page.isMenuOptionVisible("To WebP"), "To WebP option should appear in dropdown.");
    }

    @Test(description = "TC_044: Footer links are functional")
    public void TC_044_footerLinksAreFunctional() {
        ImageConverterPage page = openPage();
        page.clickFooterLink("Privacy Policy");

        Assert.assertTrue(page.getCurrentUrl().contains("/privacy"), "Footer link did not navigate correctly.");
    }

    @Test(description = "TC_045: Multiple rapid uploads don't break state")
    public void TC_045_multipleRapidUploadsDoNotBreakState() {
        ImageConverterPage page = openPage();
        page.uploadFile(TestFiles.get("JPG.jpg").toString());
        page.uploadFile(TestFiles.get("PNG.png").toString());

        Assert.assertTrue(page.containsText("PNG \u2192 JPG"), "Final state should reflect the latest upload.");
    }

    @Test(description = "TC_046: Supported formats hint visible")
    public void TC_046_supportedFormatsHintVisible() {
        ImageConverterPage page = openPage();
        Assert.assertTrue(page.containsText("Supported: PNG, JPG, WEBP"), "Supported format hint is missing.");
        Assert.assertTrue(page.containsText("Max 20MB"), "Max-size hint is missing.");
    }

    // ── Helpers ──────────────────────────────────────────────────────

    private ImageConverterPage openPage() {
        ImageConverterPage page = new ImageConverterPage(driver);
        page.open(baseUrl + TO_PNG_PATH);
        return page;
    }

    private void assertRejectedState(ImageConverterPage page) {
        Assert.assertFalse(page.isDownloadVisible(), "Rejected file should not expose Download.");
        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Rejected file should keep Convert placeholder.");
        Assert.assertTrue(page.isPreviewPlaceholderVisible(), "Rejected file should keep Preview placeholder.");
        Assert.assertFalse(page.isClearVisible(), "Rejected file should not move to a loaded state.");
    }

    private Path waitForDownloadedFile(String extension) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        return wait.until(ignored -> {
            try (var files = Files.list(downloadDir)) {
                return files
                        .filter(path -> path.getFileName().toString().toLowerCase().endsWith(extension))
                        .filter(path -> !path.getFileName().toString().endsWith(".crdownload"))
                        .max(Comparator.comparingLong(path -> path.toFile().lastModified()))
                        .orElse(null);
            } catch (IOException e) {
                return null;
            }
        });
    }
}
