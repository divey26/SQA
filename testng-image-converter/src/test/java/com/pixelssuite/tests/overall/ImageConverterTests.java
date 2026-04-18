package com.pixelssuite.tests.overall;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.pixelssuite.base.BaseTest;
import com.pixelssuite.pages.ImageConverterPage;
import com.pixelssuite.utils.TestFiles;

public class ImageConverterTests extends BaseTest {

    @Test(description = "Verify JPG upload on To PNG page and confirm PNG download")
    public void tcAuto001_uploadJpgAndDownloadPng() throws IOException {
        ImageConverterPage page = new ImageConverterPage(driver);
        page.open(baseUrl + "/convert-to-png");
        page.uploadFile(TestFiles.get("JPG.jpg").toString());

        Assert.assertTrue(page.containsText("Size:"), "Image dimensions were not displayed.");
        Assert.assertTrue(page.containsText("JPG \u2192 PNG"), "Expected JPG to PNG option was missing.");
        Assert.assertTrue(page.isDownloadVisible(), "Download button was not visible after upload.");
        Assert.assertEquals(page.getSelectedFormatValue(), "image/png", "PNG was not selected by default.");

        page.clickDownload();
        Path downloaded = waitForDownloadedFile(".png");

        Assert.assertTrue(Files.exists(downloaded), "PNG output file was not downloaded.");
        Assert.assertTrue(Files.size(downloaded) > 0, "Downloaded PNG file was empty.");
    }

    @Test(description = "Verify PNG upload on To JPG page and confirm JPG download")
    public void tcAuto002_uploadPngAndDownloadJpg() throws IOException {
        ImageConverterPage page = new ImageConverterPage(driver);
        page.open(baseUrl + "/convert-to-jpg");
        page.uploadFile(TestFiles.get("PNG.png").toString());

        Assert.assertTrue(page.containsText("Size:"), "Image dimensions were not displayed.");
        Assert.assertTrue(page.containsText("PNG \u2192 JPG"), "Expected PNG to JPG option was missing.");
        Assert.assertTrue(page.isDownloadVisible(), "Download button was not visible after upload.");
        Assert.assertEquals(page.getSelectedFormatValue(), "image/jpeg", "JPG was not selected by default.");

        page.clickDownload();
        Path downloaded = waitForDownloadedFile(".jpg");

        Assert.assertTrue(Files.exists(downloaded), "JPG output file was not downloaded.");
        Assert.assertTrue(Files.size(downloaded) > 0, "Downloaded JPG file was empty.");
    }

    @Test(description = "Verify JPG upload on To WebP page and confirm WebP download")
    public void tcAuto003_uploadJpgAndDownloadWebp() throws IOException {
        ImageConverterPage page = new ImageConverterPage(driver);
        page.open(baseUrl + "/convert-to-webp");
        page.uploadFile(TestFiles.get("JPG.jpg").toString());

        Assert.assertTrue(page.containsText("Size:"), "Image dimensions were not displayed.");
        Assert.assertTrue(page.containsText("JPG \u2192 WebP"), "Expected JPG to WebP option was missing.");
        Assert.assertTrue(page.isDownloadVisible(), "Download button was not visible after upload.");
        Assert.assertEquals(page.getSelectedFormatValue(), "image/webp", "WebP was not selected by default.");

        page.clickDownload();
        Path downloaded = waitForDownloadedFile(".webp");

        Assert.assertTrue(Files.exists(downloaded), "WebP output file was not downloaded.");
        Assert.assertTrue(Files.size(downloaded) > 0, "Downloaded WebP file was empty.");
    }

    @Test(description = "Verify unsupported PDF does not produce a downloadable conversion")
    public void tcAuto004_uploadPdfShouldNotProducePreviewOrDownload() {
        ImageConverterPage page = new ImageConverterPage(driver);
        page.open(baseUrl + "/convert-to-png");
        page.uploadFile(TestFiles.get("sample.pdf").toString());

        Assert.assertTrue(page.isClearVisible(), "The page did not register the upload action.");
        Assert.assertFalse(page.isDownloadVisible(), "PDF unexpectedly produced a downloadable conversion.");
        Assert.assertTrue(page.containsText("Select an image to convert."),
                "Expected placeholder text for invalid file was missing.");
    }

    @Test(description = "Verify zero-byte image does not produce a downloadable conversion")
    public void tcAuto005_uploadZeroByteImageShouldNotProducePreviewOrDownload() {
        ImageConverterPage page = new ImageConverterPage(driver);
        page.open(baseUrl + "/convert-to-png");
        page.uploadFile(TestFiles.get("zero.png").toString());

        Assert.assertTrue(page.isClearVisible(), "The page did not register the upload action.");
        Assert.assertFalse(page.isDownloadVisible(), "Zero-byte file unexpectedly produced a downloadable conversion.");
        Assert.assertTrue(page.containsText("Select an image to convert."),
                "Expected placeholder text for zero-byte file was missing.");
    }

    @Test(description = "Document current defect: GIF is accepted although the page claims GIF is unsupported")
    public void tcAuto006_uploadGifShowsUnexpectedAcceptanceDefect() {
        ImageConverterPage page = new ImageConverterPage(driver);
        page.open(baseUrl + "/convert-to-png");
        page.uploadFile(TestFiles.get("sample.gif").toString());

        Assert.assertTrue(page.containsText("Size: 1\u00d71"), "GIF dimensions were not displayed.");
        Assert.assertTrue(page.isDownloadVisible(),
                "Current production behavior accepted GIF and exposed download options.");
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
