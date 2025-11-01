package tests;

import base.BaseTest;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import reporting.ExtentTestNGListener;

import java.io.File;
import java.time.Duration;

public class OrangeHRM_DownloadSampleCSV_Test extends BaseTest {

    @Test
    public void downloadSampleCSV_fromPIMImportData() throws Exception {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        driver.get("https://opensource-demo.orangehrmlive.com/");
        log(Status.INFO, "Opened OrangeHRM demo");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("Admin");
        driver.findElement(By.name("password")).sendKeys("admin123");
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("h6.oxd-text--h6.oxd-topbar-header-breadcrumb-module")));
        log(Status.PASS, "Logged in successfully");

        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[normalize-space()='PIM']"))).click();
        log(Status.INFO, "Opened PIM");

        WebElement configurationMenu = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[normalize-space()='Configuration']")));
        configurationMenu.click();

        WebElement importData = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[normalize-space()='Import Data']")));
        importData.click();
        log(Status.INFO, "Opened PIM → Configuration → Import Data");

        WebElement downloadLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[normalize-space()='Download']")));
        String href = downloadLink.getAttribute("href");
        log(Status.INFO, "Clicking Download link: " + (href != null ? href : "no-href-visible"));
        new Actions(driver).moveToElement(downloadLink).pause(Duration.ofMillis(300)).click().perform();

        File downloaded = waitForNewDownload(25);
        Assert.assertNotNull(downloaded, "No file was downloaded!");
        log(Status.PASS, "Downloaded file: <b>" + downloaded.getName() + "</b> (" + downloaded.length() + " bytes)");
        ExtentTestNGListener.getTest().info("Saved at: " + downloaded.getAbsolutePath());

        Assert.assertTrue(downloaded.getName().toLowerCase().endsWith(".csv"),
                "Expected a CSV file, got: " + downloaded.getName());
        Assert.assertTrue(downloaded.length() > 0, "Downloaded CSV is empty!");
    }

}
