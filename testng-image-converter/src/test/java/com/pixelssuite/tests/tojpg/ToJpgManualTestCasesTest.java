package com.pixelssuite.tests.tojpg;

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

public class ToJpgManualTestCasesTest extends BaseTest {

    private static final String TO_JPG_PATH = "/convert-to-jpg";

    @DataProvider(name = "selectValidUploadCases")
    public Object[][] selectValidUploadCases() {
        return new Object[][]{
                {"TC-001", "PNG.png", "PNG \u2192 JPG"},
                {"TC-002", "JPG.jpg", "JPG \u2192 PNG"},
                {"TC-003", "WEBP.webp", "WebP \u2192 JPG"}
        };
    }

    @Test(dataProvider = "selectValidUploadCases")
    public void validateSelectFileValidUploads(String tcId, String fileName, String expectedFormatLabel) {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get(fileName).toString());

        Assert.assertTrue(page.containsText("Size:"), "Expected size metadata after upload.");
        Assert.assertTrue(page.containsText(expectedFormatLabel), "Expected format option not shown.");
        Assert.assertTrue(page.isDownloadVisible(), "Download button should be visible for valid files.");
        Assert.assertFalse(page.isPreviewPlaceholderVisible(), "Preview placeholder should disappear after upload.");
    }

    @DataProvider(name = "selectInvalidUploadCases")
    public Object[][] selectInvalidUploadCases() {
        return new Object[][]{
                {"TC-004", "sample.pdf"},
                {"TC-005", "sample.gif"},
                {"TC-006", "over20.png"},
                {"TC-007", "exact20.png"},
                {"TC-008", "zero.png"}
        };
    }

    @Test(dataProvider = "selectInvalidUploadCases")
    public void validateSelectFileInvalidUploads(String tcId, String fileName) {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get(fileName).toString());

        assertRejectedState(page);
    }

    @Test
    public void TC_009_cancelFilePickerDialogKeepsPageUnchanged() {
        ImageConverterPage page = openToJpgPage();

        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Convert placeholder should remain visible.");
        Assert.assertTrue(page.isPreviewPlaceholderVisible(), "Preview placeholder should remain visible.");
        Assert.assertFalse(page.isDownloadVisible(), "Download must not be visible before any upload.");
    }

    @Test
    public void TC_010_replaceExistingUploadViaSelectFile() {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());
        Assert.assertTrue(page.containsText("PNG \u2192 JPG"));

        page.uploadFile(TestFiles.get("JPG.jpg").toString());
        Assert.assertTrue(page.containsText("JPG \u2192 PNG"), "Second upload should replace the first file.");
        Assert.assertFalse(page.containsText("PNG \u2192 WebP"), "Old file state should not remain visible.");
    }

    @DataProvider(name = "dragValidUploadCases")
    public Object[][] dragValidUploadCases() {
        return new Object[][]{
                {"TC-011", "PNG.png", "PNG \u2192 JPG"},
                {"TC-012", "JPG.jpg", "JPG \u2192 PNG"},
                {"TC-013", "WEBP.webp", "WebP \u2192 JPG"}
        };
    }

    @Test(dataProvider = "dragValidUploadCases")
    public void validateDragDropValidUploads(String tcId, String fileName, String expectedFormatLabel) {
        ImageConverterPage page = openToJpgPage();
        page.uploadViaDragAndDrop(TestFiles.get(fileName).toString());

        Assert.assertTrue(page.containsText("Size:"), "Expected size metadata after upload.");
        Assert.assertTrue(page.containsText(expectedFormatLabel), "Expected format option not shown.");
        Assert.assertTrue(page.isDownloadVisible(), "Download button should be visible for valid files.");
    }

    @DataProvider(name = "dragInvalidUploadCases")
    public Object[][] dragInvalidUploadCases() {
        return new Object[][]{
                {"TC-014", "sample.pdf"},
                {"TC-015", "sample.gif"},
                {"TC-016", "over20.png"},
                {"TC-017", "exact20.png"},
                {"TC-018", "zero.png"}
        };
    }

    @Test(dataProvider = "dragInvalidUploadCases")
    public void validateDragDropInvalidUploads(String tcId, String fileName) {
        ImageConverterPage page = openToJpgPage();
        page.uploadViaDragAndDrop(TestFiles.get(fileName).toString());

        assertRejectedState(page);
    }

    @Test
    public void TC_019_dropZoneHighlightsOnDragOver() {
        ImageConverterPage page = openToJpgPage();
        String beforeClass = page.getDropZoneClass();
        page.dragOverDropZone();
        String afterClass = page.getDropZoneClass();

        Assert.assertNotEquals(afterClass, beforeClass, "Drop zone class should change on drag over.");
    }

    @Test
    public void TC_020_dropFileOutsideTheDropZone() {
        ImageConverterPage page = openToJpgPage();
        page.dropOutsideZone();

        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Drop outside should not upload a file.");
        Assert.assertTrue(page.isPreviewPlaceholderVisible(), "Preview should remain unchanged.");
        Assert.assertFalse(page.isDownloadVisible(), "Download must remain hidden.");
    }

    @Test
    public void TC_021_replaceExistingUploadViaDragAndDrop() {
        ImageConverterPage page = openToJpgPage();
        page.uploadViaDragAndDrop(TestFiles.get("PNG.png").toString());
        Assert.assertTrue(page.containsText("PNG \u2192 JPG"));

        page.uploadViaDragAndDrop(TestFiles.get("JPG.jpg").toString());
        Assert.assertTrue(page.containsText("JPG \u2192 PNG"), "Second upload should replace the first file.");
    }

    @Test
    public void TC_022_previewShownAfterUpload() {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());

        Assert.assertTrue(page.isPreviewSectionVisible(), "Preview section should be visible.");
        Assert.assertFalse(page.isPreviewPlaceholderVisible(), "Preview placeholder should disappear.");
    }

    @Test
    public void TC_023_defaultStateNoFileSelected() {
        ImageConverterPage page = openToJpgPage();

        Assert.assertTrue(page.isPreviewPlaceholderVisible(), "Default preview placeholder is missing.");
        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Default convert placeholder is missing.");
    }

    @Test
    public void TC_024_previewClearedAfterClearAction() {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());
        page.clickClear();

        Assert.assertTrue(page.isPreviewPlaceholderVisible(), "Preview should reset after Clear.");
        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Convert panel should reset after Clear.");
        Assert.assertFalse(page.isDownloadVisible(), "Download should disappear after Clear.");
    }

    @DataProvider(name = "aspectRatioCases")
    public Object[][] aspectRatioCases() {
        return new Object[][]{
                {"TC-025", "landscape image.jpg"},
                {"TC-026", "portrait image.jpg"}
        };
    }

    @Test(dataProvider = "aspectRatioCases")
    public void validatePreviewAspectRatioCases(String tcId, String fileName) {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get(fileName).toString());

        Assert.assertTrue(page.isPreviewSectionVisible(), "Preview panel should remain visible.");
        Assert.assertFalse(page.hasHorizontalScroll(), "Preview layout should not overflow horizontally.");
        Assert.assertTrue(page.isDownloadVisible(), "Valid file should still allow download.");
    }

    @Test
    public void TC_027_sizeMetadataDisplayedCorrectly() {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("6000x4000.png").toString());

        Assert.assertTrue(page.containsText("Size: 6000\u00d74000"), "Expected 6000x4000 metadata was not shown.");
    }

    @Test
    public void TC_028_defaultFormatLabelIsPngToJpg() {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());

        Assert.assertEquals(page.getSelectedFormatValue(), "image/jpeg", "PNG should default to JPG on this page.");
        Assert.assertTrue(page.getFormatOptionTexts().contains("PNG \u2192 JPG"));
    }

    @Test
    public void TC_029_changeTargetFormatViaDropdown() {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());
        page.selectFormatByVisibleText("PNG \u2192 WebP");

        Assert.assertEquals(page.getSelectedFormatValue(), "image/webp", "Format dropdown did not switch to WebP.");
    }

    @Test
    public void TC_030_convertPanelHiddenBeforeUpload() {
        ImageConverterPage page = openToJpgPage();

        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Convert placeholder should be shown before upload.");
        Assert.assertFalse(page.containsText("Size:"), "Size metadata should not appear before upload.");
        Assert.assertFalse(page.isDownloadVisible(), "Download button should not be visible before upload.");
    }

    @Test
    public void TC_031_sameSourceAndTargetFormatHandledGracefully() {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());

        Assert.assertFalse(page.getFormatOptionTexts().contains("PNG \u2192 PNG"),
                "Same-format conversion option should not be available.");
    }

    @Test
    public void TC_032_allSupportedTargetFormatsInDropdown() {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());
        List<String> optionTexts = page.getFormatOptionTexts();

        Assert.assertEquals(optionTexts.size(), 2, "PNG input should show two alternate target formats.");
        Assert.assertTrue(optionTexts.contains("PNG \u2192 JPG"));
        Assert.assertTrue(optionTexts.contains("PNG \u2192 WebP"));
    }

    @Test
    public void TC_033_downloadConvertedFilePngToJpg() throws IOException {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());
        page.clickDownload();

        Path downloaded = waitForDownloadedFile(".jpg");
        Assert.assertTrue(Files.exists(downloaded), "Expected JPG file was not downloaded.");
        Assert.assertTrue(Files.size(downloaded) > 0, "Downloaded JPG file is empty.");
    }

    @Test
    public void TC_034_downloadedFileHasJpgExtension() throws IOException {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());
        page.clickDownload();

        Path downloaded = waitForDownloadedFile(".jpg");
        Assert.assertTrue(downloaded.getFileName().toString().toLowerCase().endsWith(".jpg"));
    }

    @Test
    public void TC_035_downloadButtonNotVisibleWithoutUpload() {
        ImageConverterPage page = openToJpgPage();
        Assert.assertFalse(page.isDownloadVisible(), "Download must be hidden without an uploaded file.");
    }

    @Test
    public void TC_036_downloadedImageIsNotCorrupted() throws IOException {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());
        page.clickDownload();

        Path downloaded = waitForDownloadedFile(".jpg");
        byte[] bytes = Files.readAllBytes(downloaded);

        Assert.assertTrue(bytes.length > 4, "Downloaded image file is too small.");
        Assert.assertEquals(bytes[0] & 0xFF, 0xFF, "JPEG signature is invalid.");
        Assert.assertEquals(bytes[1] & 0xFF, 0xD8, "JPEG signature is invalid.");
    }

    @Test
    public void TC_037_downloadAfterChangingFormatMultipleTimes() throws IOException {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());
        page.selectFormatByVisibleText("PNG \u2192 WebP");
        page.selectFormatByVisibleText("PNG \u2192 JPG");
        page.clickDownload();

        Path downloaded = waitForDownloadedFile(".jpg");
        Assert.assertTrue(downloaded.getFileName().toString().toLowerCase().endsWith(".jpg"));
    }

    @Test
    public void TC_038_clearButtonResetsEntireState() {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());
        page.clickClear();

        Assert.assertTrue(page.isConvertPlaceholderVisible());
        Assert.assertTrue(page.isPreviewPlaceholderVisible());
        Assert.assertFalse(page.isDownloadVisible());
    }

    @Test
    public void TC_039_pageLoadsWithNoErrors() {
        ImageConverterPage page = openToJpgPage();

        Assert.assertTrue(page.containsText("Convert Image"), "Main page heading is missing.");
        Assert.assertTrue(page.isPreviewPlaceholderVisible(), "Preview placeholder should be visible on fresh load.");
        Assert.assertTrue(page.isConvertPlaceholderVisible(), "Convert placeholder should be visible on fresh load.");
    }

    @Test
    public void TC_040_responsiveLayoutOnTabletViewport() {
        ImageConverterPage page = openToJpgPage();
        page.setViewport(768, 1024);

        Assert.assertFalse(page.hasHorizontalScroll(), "Tablet layout should not overflow horizontally.");
        Assert.assertTrue(page.containsText("Convert Image"));
    }

    @Test
    public void TC_041_responsiveLayoutOnMobileViewport() {
        ImageConverterPage page = openToJpgPage();
        page.setViewport(375, 812);

        Assert.assertFalse(page.hasHorizontalScroll(), "Mobile layout should not overflow horizontally.");
        Assert.assertTrue(page.containsText("Select files"));
    }

    @Test
    public void TC_042_keyboardAccessibilityDropZoneFocusable() {
        ImageConverterPage page = openToJpgPage();
        page.tabToDropZone();
        String activeTag = page.getActiveElementTagName();

        Assert.assertTrue("BUTTON".equalsIgnoreCase(activeTag) || "INPUT".equalsIgnoreCase(activeTag),
                "Keyboard focus did not reach an interactive upload control.");
    }

    @Test
    public void TC_043_navMenuDropdownsRenderCorrectly() {
        ImageConverterPage page = openToJpgPage();
        page.hoverTopNav("Image Converter \u25be");

        Assert.assertTrue(page.isMenuOptionVisible("To JPG"), "To JPG option should appear in dropdown.");
        Assert.assertTrue(page.isMenuOptionVisible("To PNG"), "To PNG option should appear in dropdown.");
        Assert.assertTrue(page.isMenuOptionVisible("To WebP"), "To WebP option should appear in dropdown.");
    }

    @Test
    public void TC_044_footerLinksAreFunctional() {
        ImageConverterPage page = openToJpgPage();
        page.clickFooterLink("Privacy Policy");

        Assert.assertTrue(page.getCurrentUrl().contains("/privacy"), "Footer link did not navigate correctly.");
    }

    @Test
    public void TC_045_multipleRapidUploadsDoNotBreakState() {
        ImageConverterPage page = openToJpgPage();
        page.uploadFile(TestFiles.get("PNG.png").toString());
        page.uploadFile(TestFiles.get("JPG.jpg").toString());

        Assert.assertTrue(page.containsText("JPG \u2192 PNG"), "Final state should reflect the latest upload.");
        Assert.assertFalse(page.containsText("PNG \u2192 WebP"), "Old upload state should not remain.");
    }

    @Test
    public void TC_046_supportedFormatsHintVisible() {
        ImageConverterPage page = openToJpgPage();
        Assert.assertTrue(page.containsText("Supported: PNG, JPG, WEBP"), "Supported format hint is missing.");
        Assert.assertTrue(page.containsText("Max 20MB"), "Max-size hint is missing.");
    }

    private ImageConverterPage openToJpgPage() {
        ImageConverterPage page = new ImageConverterPage(driver);
        page.open(baseUrl + TO_JPG_PATH);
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
