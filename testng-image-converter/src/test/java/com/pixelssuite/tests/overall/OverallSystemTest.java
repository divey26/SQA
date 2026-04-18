package com.pixelssuite.tests.overall;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.pixelssuite.base.BaseTest;
import java.time.Duration;

/**
 * Overall System Tests covering different features of PixelsSuite.
 * Requirement: "Each member should use the tool to test the whole system"
 */
public class OverallSystemTest extends BaseTest {

    @Test(description = "Verify Document Converter - Image to PDF upload functionality")
    public void testImageToPdfUpload() {
        driver.get(baseUrl + "/image-to-pdf");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        
        // Find the hidden file input
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[type='file']")));
        input.sendKeys(com.pixelssuite.utils.TestFiles.get("JPG.jpg").toString());

        // Verify that the "Clear" button appears after upload
        WebElement clearBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Clear']")));
        Assert.assertTrue(clearBtn.isDisplayed(), "Clear button should be visible after uploading to Image to PDF");
    }

    @Test(description = "Verify PDF to Word converter page loads")
    public void testPdfToWordPage() {
        driver.get(baseUrl + "/pdf-to-word");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement uploadArea = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'Drag and drop your file here')]")));
        Assert.assertTrue(uploadArea.isDisplayed(), "Upload area should be visible on PDF to Word page");
    }

    @Test(description = "Verify Image Resizer upload functionality")
    public void testResizeImageUpload() {
        driver.get(baseUrl + "/resize-image");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[type='file']")));
        input.sendKeys(com.pixelssuite.utils.TestFiles.get("PNG.png").toString());

        // On Resize page, check if the width input or clear button appears
        WebElement clearBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Clear']")));
        Assert.assertTrue(clearBtn.isDisplayed(), "Clear button should be visible after uploading to Resize Image");
    }

    @Test(description = "Verify Image Cropper page loads")
    public void testCropImagePage() {
        driver.get(baseUrl + "/crop-image");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement uploadArea = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'Drag and drop your file here')]")));
        Assert.assertTrue(uploadArea.isDisplayed(), "Upload area should be visible on Crop Image page");
    }

    @Test(description = "Verify Image Compressor upload functionality")
    public void testCompressImageUpload() {
        driver.get(baseUrl + "/compress-image");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[type='file']")));
        input.sendKeys(com.pixelssuite.utils.TestFiles.get("JPG.jpg").toString());

        // Check if the "Compress" or "Download" button appears
        WebElement clearBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Clear']")));
        Assert.assertTrue(clearBtn.isDisplayed(), "Clear button should be visible after uploading to Compress Image");
    }

    @Test(description = "Verify Color Picker tool loads")
    public void testColorPickerPage() {
        driver.get(baseUrl + "/color-picker");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.urlContains("/color-picker"));
        WebElement content = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'Color Picker')]")));
        Assert.assertTrue(content.isDisplayed(), "Color picker content should be visible");
    }

    @Test(description = "Verify Meme Generator tool loads")
    public void testMemeGeneratorPage() {
        driver.get(baseUrl + "/meme-generator");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.urlContains("/meme-generator"));
        WebElement content = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'Meme Generator')]")));
        Assert.assertTrue(content.isDisplayed(), "Meme generator content should be visible");
    }

    @Test(description = "Verify Image to Text (OCR) upload functionality")
    public void testOcrUpload() {
        driver.get(baseUrl + "/image-to-text");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[type='file']")));
        input.sendKeys(com.pixelssuite.utils.TestFiles.get("JPG.jpg").toString());

        // Verify clear button
        WebElement clearBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Clear']")));
        Assert.assertTrue(clearBtn.isDisplayed(), "Clear button should be visible after uploading to OCR page");
    }
}
