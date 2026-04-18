const fs = require("fs");
const path = require("path");
const { chromium } = require("playwright");

const baseUrl = "https://www.pixelssuite.com/convert-to-jpg";
const imageDir = path.resolve(__dirname, "..", "..", "test image");
const outputDir = path.resolve(__dirname, "..", "docs", "manual-case-screenshots");

const files = {
  png: path.join(imageDir, "PNG.png"),
  jpg: path.join(imageDir, "JPG.jpg"),
  webp: path.join(imageDir, "WEBP.webp"),
  pdf: path.join(imageDir, "sample.pdf"),
  gif: path.join(imageDir, "sample.gif"),
  over20: path.join(imageDir, "over20.png"),
  exact20: path.join(imageDir, "exact20.png"),
  zero: path.join(imageDir, "zero.png"),
  landscape: path.join(imageDir, "landscape image.jpg"),
  portrait: path.join(imageDir, "portrait image.jpg"),
  hiRes: path.join(imageDir, "6000x4000.png"),
};

async function openPage(browser, viewport = { width: 1440, height: 1200 }) {
  const context = await browser.newContext({ acceptDownloads: true, viewport });
  const page = await context.newPage();
  await page.goto(baseUrl, { waitUntil: "domcontentloaded", timeout: 120000 });
  await page.waitForTimeout(1800);
  return { context, page };
}

async function upload(page, filePath) {
  await page.locator("input[type=file]").setInputFiles(filePath);
  await page.waitForTimeout(2200);
}

async function capture(tcId, page) {
  const filePath = path.join(outputDir, `${tcId}.png`);
  await page.screenshot({ path: filePath, fullPage: true });
}

async function clickDownload(page) {
  const button = page.getByRole("button", { name: "Download" });
  if (await button.count()) {
    await Promise.allSettled([
      page.waitForEvent("download", { timeout: 10000 }),
      button.click(),
    ]);
    await page.waitForTimeout(1000);
  }
}

async function selectFormatValue(page, value) {
  const select = page.locator("select");
  await select.evaluate((element) => {
    element.disabled = false;
  });
  await page.selectOption("select", { value, force: true });
  await page.waitForTimeout(500);
}

async function captureSimpleUpload(browser, tcId, filePath) {
  const { context, page } = await openPage(browser);
  await upload(page, filePath);
  await capture(tcId, page);
  await context.close();
}

async function captureInvalidUpload(browser, tcId, filePath) {
  const { context, page } = await openPage(browser);
  await upload(page, filePath);
  await capture(tcId, page);
  await context.close();
}

async function main() {
  fs.mkdirSync(outputDir, { recursive: true });
  const browser = await chromium.launch({
    headless: true,
    executablePath: "C:/Program Files/Google/Chrome/Application/chrome.exe",
  });

  try {
    for (const [tcId, filePath] of [
      ["TC-001", files.png],
      ["TC-002", files.jpg],
      ["TC-003", files.webp],
      ["TC-004", files.pdf],
      ["TC-005", files.gif],
      ["TC-006", files.over20],
      ["TC-007", files.exact20],
      ["TC-008", files.zero],
    ]) {
      await captureSimpleUpload(browser, tcId, filePath);
    }

    {
      const { context, page } = await openPage(browser);
      await capture("TC-009", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await upload(page, files.png);
      await upload(page, files.jpg);
      await capture("TC-010", page);
      await context.close();
    }

    for (const [tcId, filePath] of [
      ["TC-011", files.png],
      ["TC-012", files.jpg],
      ["TC-013", files.webp],
      ["TC-014", files.pdf],
      ["TC-015", files.gif],
      ["TC-016", files.over20],
      ["TC-017", files.exact20],
      ["TC-018", files.zero],
    ]) {
      await captureInvalidUpload(browser, tcId, filePath);
    }

    {
      const { context, page } = await openPage(browser);
      const zone = page.locator("text=Drag and drop your file here").locator("..");
      await page.evaluate(() => {
        const zone = [...document.querySelectorAll("div")]
          .find((el) => el.textContent && el.textContent.includes("Drag and drop your file here"));
        const target = zone && zone.closest("div.border-dashed");
        if (target) {
          const data = new DataTransfer();
          target.dispatchEvent(new DragEvent("dragenter", { bubbles: true, cancelable: true, dataTransfer: data }));
          target.dispatchEvent(new DragEvent("dragover", { bubbles: true, cancelable: true, dataTransfer: data }));
        }
      });
      await page.waitForTimeout(500);
      await capture("TC-019", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await page.evaluate(() => {
        const data = new DataTransfer();
        document.body.dispatchEvent(new DragEvent("drop", { bubbles: true, cancelable: true, dataTransfer: data }));
      });
      await page.waitForTimeout(300);
      await capture("TC-020", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await upload(page, files.png);
      await upload(page, files.webp);
      await capture("TC-021", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await upload(page, files.png);
      await capture("TC-022", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await capture("TC-023", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await upload(page, files.png);
      await page.getByRole("button", { name: "Clear" }).click();
      await page.waitForTimeout(800);
      await capture("TC-024", page);
      await context.close();
    }

    for (const [tcId, filePath] of [
      ["TC-025", files.landscape],
      ["TC-026", files.portrait],
    ]) {
      await captureSimpleUpload(browser, tcId, filePath);
    }

    {
      const { context, page } = await openPage(browser);
      await upload(page, files.hiRes);
      await capture("TC-027", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await upload(page, files.png);
      await capture("TC-028", page);
      await selectFormatValue(page, "image/webp");
      await capture("TC-029", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await capture("TC-030", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await upload(page, files.png);
      await capture("TC-031", page);
      await capture("TC-032", page);
      await context.close();
    }

    for (const tcId of ["TC-033", "TC-034", "TC-036"]) {
      const { context, page } = await openPage(browser);
      await upload(page, files.png);
      await clickDownload(page);
      await capture(tcId, page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await capture("TC-035", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await upload(page, files.png);
      await selectFormatValue(page, "image/webp");
      await selectFormatValue(page, "image/jpeg");
      await clickDownload(page);
      await capture("TC-037", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await upload(page, files.png);
      await page.getByRole("button", { name: "Clear" }).click();
      await page.waitForTimeout(800);
      await capture("TC-038", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await capture("TC-039", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser, { width: 768, height: 1024 });
      await page.waitForTimeout(500);
      await capture("TC-040", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser, { width: 375, height: 812 });
      await page.waitForTimeout(500);
      await capture("TC-041", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await page.keyboard.press("Tab");
      await page.waitForTimeout(300);
      await capture("TC-042", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await page.locator("button", { hasText: "Image Converter" }).click();
      await page.waitForTimeout(400);
      await capture("TC-043", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await page.getByRole("link", { name: "Privacy Policy" }).click();
      await page.waitForTimeout(800);
      await capture("TC-044", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await upload(page, files.png);
      await upload(page, files.jpg);
      await capture("TC-045", page);
      await context.close();
    }

    {
      const { context, page } = await openPage(browser);
      await capture("TC-046", page);
      await context.close();
    }
  } finally {
    await browser.close();
  }
}

main().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
