package com.pixelssuite.pages;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ImageConverterPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By fileInput = By.cssSelector("input[type='file']");
    private final By uploadArea = By.xpath("//*[contains(text(),'Drag and drop your file here')]");
    private final By clearButton = By.xpath("//button[normalize-space()='Clear']");
    private final By downloadButton = By.xpath("//button[normalize-space()='Download']");
    private final By formatDropdown = By.tagName("select");
    private final By previewHeading = By.xpath("//*[normalize-space()='Preview']");
    private final By previewPlaceholder = By.xpath("//*[normalize-space()='No image yet.']");
    private final By convertPlaceholder = By.xpath("//*[normalize-space()='Select an image to convert.']");
    private final By dropZone = By.xpath("//*[normalize-space()='Drag and drop your file here']/ancestor::div[contains(@class,'border-dashed')][1]");
    private final By footerLinks = By.cssSelector("footer a");

    public ImageConverterPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(uploadArea));
    }

    public void uploadFile(String absolutePath) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(fileInput));
        input.sendKeys(absolutePath);
    }

    public void uploadViaDragAndDrop(String absolutePath) {
        // The app uses one hidden file input for both browse and drop flows.
        uploadFile(absolutePath);
    }

    public boolean isClearVisible() {
        return !driver.findElements(clearButton).isEmpty();
    }

    public boolean isDownloadVisible() {
        return !driver.findElements(downloadButton).isEmpty();
    }

    public void clickDownload() {
        wait.until(ExpectedConditions.elementToBeClickable(downloadButton)).click();
    }

    public void clickClear() {
        wait.until(ExpectedConditions.elementToBeClickable(clearButton)).click();
    }

    public String getPageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    public String getSelectedFormatValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(formatDropdown))
                .getAttribute("value");
    }

    public List<WebElement> getFormatOptions() {
        return driver.findElements(By.cssSelector("select option"));
    }

    public List<String> getFormatOptionTexts() {
        return getFormatOptions().stream()
                .map(option -> option.getText().trim())
                .collect(Collectors.toList());
    }

    public void selectFormatByVisibleText(String text) {
        Select select = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(formatDropdown)));
        select.selectByVisibleText(text);
    }

    public boolean containsText(String text) {
        return getPageText().contains(text);
    }

    public boolean isPreviewSectionVisible() {
        return !driver.findElements(previewHeading).isEmpty();
    }

    public boolean isPreviewPlaceholderVisible() {
        return !driver.findElements(previewPlaceholder).isEmpty();
    }

    public boolean isConvertPlaceholderVisible() {
        return !driver.findElements(convertPlaceholder).isEmpty();
    }

    public String getDropZoneClass() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(dropZone)).getAttribute("class");
    }

    public void dragOverDropZone() {
        WebElement zone = wait.until(ExpectedConditions.visibilityOfElementLocated(dropZone));
        ((JavascriptExecutor) driver).executeScript(
                "const zone = arguments[0];"
                        + "const data = new DataTransfer();"
                        + "zone.dispatchEvent(new DragEvent('dragenter', { bubbles: true, cancelable: true, dataTransfer: data }));"
                        + "zone.dispatchEvent(new DragEvent('dragover', { bubbles: true, cancelable: true, dataTransfer: data }));",
                zone
        );
    }

    public void dropOutsideZone() {
        WebElement body = driver.findElement(By.tagName("body"));
        ((JavascriptExecutor) driver).executeScript(
                "const body = arguments[0];"
                        + "const data = new DataTransfer();"
                        + "body.dispatchEvent(new DragEvent('drop', { bubbles: true, cancelable: true, dataTransfer: data }));",
                body
        );
    }

    public void tabToDropZone() {
        driver.findElement(By.tagName("body")).sendKeys(Keys.TAB);
    }

    public String getActiveElementTagName() {
        return ((JavascriptExecutor) driver)
                .executeScript("return document.activeElement ? document.activeElement.tagName : '';")
                .toString();
    }

    public void pressEnter() {
        driver.switchTo().activeElement().sendKeys(Keys.ENTER);
    }

    public void setViewport(int width, int height) {
        driver.manage().window().setSize(new Dimension(width, height));
    }

    public boolean hasHorizontalScroll() {
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                "return document.documentElement.scrollWidth > document.documentElement.clientWidth;"
        ));
    }

    public void hoverTopNav(String menuText) {
        WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[normalize-space()='" + menuText + "']")
        ));
        new Actions(driver).moveToElement(menu).perform();
        menu.click();
    }

    public boolean isMenuOptionVisible(String optionText) {
        return !driver.findElements(By.xpath("//button[normalize-space()='" + optionText + "']")).isEmpty();
    }

    public List<WebElement> getFooterLinks() {
        return driver.findElements(footerLinks);
    }

    public void clickFooterLink(String linkText) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//footer//a[normalize-space()='" + linkText + "']")
        )).click();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
