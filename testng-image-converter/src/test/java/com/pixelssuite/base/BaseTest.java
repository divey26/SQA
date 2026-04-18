package com.pixelssuite.base;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import io.github.bonigarcia.wdm.WebDriverManager;

public abstract class BaseTest {

    protected WebDriver driver;
    protected String baseUrl;
    protected Path downloadDir;
    protected Path screenshotDir;

    @BeforeSuite
    public void setUpSuiteDirectories() throws IOException {
        downloadDir = Paths.get(System.getProperty("downloadDir", "target/downloads"))
                .toAbsolutePath()
                .normalize();
        screenshotDir = Paths.get(System.getProperty("screenshotDir", "target/screenshots"))
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(downloadDir);
        Files.createDirectories(screenshotDir);
    }

    @BeforeMethod
    public void setUp() throws IOException {
        baseUrl = System.getProperty("baseUrl", "https://www.pixelssuite.com");

        downloadDir = Paths.get(System.getProperty("downloadDir", "target/downloads"))
                .toAbsolutePath()
                .normalize();
        screenshotDir = Paths.get(System.getProperty("screenshotDir", "target/screenshots"))
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(downloadDir);
        Files.createDirectories(screenshotDir);
        clearDirectory(downloadDir);

        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--window-size=1440,1080");
        options.addArguments("--safebrowsing-disable-download-protection");
        options.addArguments("--disable-features=DownloadBubble");

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir.toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("download.directory_upgrade", true);
        prefs.put("safebrowsing.enabled", true);
        options.setExperimentalOption("prefs", prefs);

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) throws IOException {
        if (driver != null) {
            takeScreenshot(resolveScreenshotName(result));
            driver.quit();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void cleanUpSuite() {
        driver = null;
    }

    protected void takeScreenshot(String testName) throws IOException {
        File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        String fileName = testName + ".png";
        File destination = screenshotDir.resolve(fileName).toFile();
        FileUtils.copyFile(screenshot, destination);
    }

    private String resolveScreenshotName(ITestResult result) {
        Object[] parameters = result.getParameters();
        if (parameters != null) {
            for (Object parameter : parameters) {
                if (parameter instanceof String value && value.matches("TC-\\d{3}")) {
                    return value;
                }
            }
        }

        String sanitized = result.getName().replaceAll("[^A-Za-z0-9._-]", "_");
        if (sanitized.length() > 120) {
            sanitized = sanitized.substring(0, 120);
        }
        return sanitized;
    }

    private void clearDirectory(Path directory) throws IOException {
        FileUtils.cleanDirectory(directory.toFile());
    }
}
