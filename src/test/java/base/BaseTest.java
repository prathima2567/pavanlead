package base;

import com.aventstack.extentreports.Status;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.*;
import reporting.ExtentTestNGListener;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.util.HashMap;
import java.util.UUID;

public class BaseTest {
    protected WebDriver driver;
    protected Path downloadDir;

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        downloadDir = Paths.get(System.getProperty("user.dir"), "downloads", getClass().getSimpleName());
        try { Files.createDirectories(downloadDir); } catch (IOException ignored) {}

        WebDriverManager.chromedriver().setup();

        HashMap<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir.toFile().getAbsolutePath());
        prefs.put("download.prompt_for_download", false);
        prefs.put("download.directory_upgrade", true);
        prefs.put("safebrowsing.enabled", true);

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    protected void log(Status status, String msg) {
        ExtentTestNGListener.getTest().log(status, msg);
    }

    protected String takeScreenshot(String name) {
        File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        String file = System.getProperty("user.dir") + "/reports/screenshots/" +
                name + "_" + UUID.randomUUID() + ".png";
        try {
            File dest = new File(file);
            dest.getParentFile().mkdirs();
            FileUtils.copyFile(src, dest);
            return file;
        } catch (IOException e) {
            return null;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void afterEach(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            String path = takeScreenshot(result.getMethod().getMethodName());
            if (path != null) {
                result.setAttribute("screenshotPath", path);
            }
        }
    }

    protected File waitForNewDownload(int timeoutSeconds) throws InterruptedException {
        long end = System.currentTimeMillis() + timeoutSeconds * 1000L;
        long latestModified = 0;
        File latestFile = null;

        while (System.currentTimeMillis() < end) {
            File[] files = downloadDir.toFile().listFiles((dir, name) ->
                    !name.endsWith(".crdownload") && !name.endsWith(".tmp"));
            if (files != null && files.length > 0) {
                for (File f : files) {
                    if (f.lastModified() > latestModified) {
                        latestModified = f.lastModified();
                        latestFile = f;
                    }
                }
            }
            if (latestFile != null) return latestFile;
            Thread.sleep(500);
        }
        return null;
    }
}
