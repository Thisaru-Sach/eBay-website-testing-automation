package question02;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import java.time.Duration;

public class DependencyTest {

    static WebDriver driver;
    static WebDriverWait wait;

    // ================================================================
    // TEST 1 — ROOT
    // Reads 'browser' parameter from testng.xml suite level.
    // ================================================================
    @Test
    @Parameters({"browser"})
    public void testOpenBrowser(@Optional("chrome") String browser) {
        System.out.println("\n[Dep 1] testOpenBrowser — browser from testng.xml: " + browser);

        switch (browser.toLowerCase()) {
            case "firefox":
                driver = new FirefoxDriver();
                break;
            case "chrome":
            default:
                driver = new ChromeDriver();
                break;
        }

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        Assert.assertNotNull(driver, "WebDriver must be initialized");
        System.out.println("[Dep 1] PASSED — " + browser + "Driver initialized successfully");

        /*
         * WHAT HAPPENS IF THIS FAILS:
         * → [2] testNavigateToEbay     : SKIPPED
         * → [3] testVerifyHomePage     : SKIPPED
         * → [4] testVerifySignInLink   : SKIPPED
         * → [5] testSearchFunctionality: SKIPPED
         * → [6] testCleanup            : RUNS (alwaysRun=true)
         */
    }

    // ================================================================
    // TEST 2 — SINGLE DEPENDENCY on testOpenBrowser
    // Reads 'baseURL' parameter from testng.xml suite level.
    // ================================================================
    @Test(dependsOnMethods = {"testOpenBrowser"})
    @Parameters({"baseURL"})
    public void testNavigateToEbay(@Optional("https://www.ebay.com") String baseURL) {
        System.out.println("\n[Dep 2] testNavigateToEbay — baseURL from testng.xml: " + baseURL);

        driver.get(baseURL);
        wait.until(ExpectedConditions.titleContains("eBay"));

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("ebay.com"),
                "URL must contain 'ebay.com'. Actual: " + currentUrl);

        System.out.println("[Dep 2] PASSED — Navigated to: " + currentUrl);
    }

    // ================================================================
    // TEST 3 — SINGLE DEPENDENCY on testNavigateToEbay
    // Sibling of testVerifySignInLink.
    // ================================================================
    @Test(dependsOnMethods = {"testNavigateToEbay"})
    public void testVerifyHomePage() {
        System.out.println("\n[Dep 3] testVerifyHomePage — depends on: testNavigateToEbay");

        String title = driver.getTitle();
        Assert.assertNotNull(title,             "Page title must not be null");
        Assert.assertTrue(title.contains("eBay"),
                "Title must contain 'eBay'. Actual: " + title);
        Assert.assertFalse(title.isEmpty(),     "Title must not be empty");

        System.out.println("[Dep 3] PASSED — Title: " + title);

    }

    // ================================================================
    // TEST 4 — SINGLE DEPENDENCY on testNavigateToEbay
    // ================================================================
    @Test(dependsOnMethods = {"testNavigateToEbay"})
    public void testVerifySignInLink() {
        System.out.println("\n[Dep 4] testVerifySignInLink — depends on: testNavigateToEbay");

        WebElement signIn = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//a[contains(text(),'Sign in') or contains(@href,'signin')]")
                )
        );

        Assert.assertTrue(signIn.isDisplayed(),       "Sign-in link must be displayed");
        Assert.assertFalse(signIn.getText().isEmpty(), "Sign-in link text must not be empty");

        System.out.println("[Dep 4] PASSED — Sign-in text: " + signIn.getText());

    }

    // ================================================================
    // TEST 5 — MULTIPLE DEPENDENCIES
    // ================================================================
    @Test(dependsOnMethods = {"testVerifyHomePage", "testVerifySignInLink"})
    @Parameters({"baseURL"})
    public void testSearchFunctionality(@Optional("https://www.ebay.com") String baseURL) {
        System.out.println("\n[Dep 5] testSearchFunctionality — depends on: testVerifyHomePage AND testVerifySignInLink");
        System.out.println("        Both dependencies must PASS for this test to execute");

        driver.get(baseURL);
        WebElement searchBox = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("gh-ac"))
        );

        Assert.assertTrue(searchBox.isDisplayed(), "Search box must be visible");
        Assert.assertTrue(searchBox.isEnabled(),   "Search box must be enabled");

        searchBox.clear();
        searchBox.sendKeys("laptop");
        Assert.assertEquals(searchBox.getAttribute("value"), "laptop",
                "Search box must contain 'laptop'");

        System.out.println("[Dep 5] PASSED — Search box contains: " + searchBox.getAttribute("value"));

    }

    // ================================================================
    // TEST 6 — alwaysRun=true CLEANUP
    // ================================================================
    @Test(dependsOnMethods = {"testSearchFunctionality"}, alwaysRun = true)
    public void testCleanup() {
        System.out.println("\n[Dep 6] testCleanup — alwaysRun=true, always runs regardless of failures");

        if (driver != null) {
            driver.quit();
            driver = null;
            System.out.println("[Dep 6] PASSED — Browser closed successfully");
        } else {
            System.out.println("[Dep 6] PASSED — Driver was null, nothing to close");
        }
    }
}