package question02;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.*;

import java.time.Duration;

public class TestExecutionControlTest {

    WebDriver driver;
    WebDriverWait wait;
    private static final String BASE_URL = "https://www.ebay.com";
    // Flag for conditional skip demo
    private boolean featureEnabled = false;

    @BeforeClass
    public void setUpClass() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterClass
    public void tearDownClass() {
        if (driver != null) driver.quit();
    }

    @BeforeMethod
    public void navigateHome() {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.titleContains("eBay"));
    }

    // Priority 1 — first to run
    @Test(priority = 1)
    public void testNavigateToHomePage() {
        System.out.println("[Priority 1] testNavigateToHomePage");
        Assert.assertTrue(driver.getTitle().contains("eBay"), "Title must contain 'eBay'");
        Assert.assertTrue(driver.getCurrentUrl().contains("ebay.com"), "URL must contain 'ebay.com'");
        System.out.println("[Priority 1] PASSED");
    }

    // Priority 2 — runs after priority 1
    @Test(priority = 2)
    public void testVerifyFormElements() {
        System.out.println("[Priority 2] testVerifyFormElements");
        WebElement searchBox = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("gh-ac"))
        );
        Assert.assertTrue(searchBox.isDisplayed(), "Search box must be displayed");
        Assert.assertTrue(driver.findElement(By.id("gh-cat")).isDisplayed(), "Category dropdown must be displayed");
        Assert.assertTrue(driver.findElement(By.cssSelector(".gh-search-button")).isEnabled(), "Search button must be enabled");
        System.out.println("[Priority 2] PASSED");
    }

    // Priority 3 — validates input constraints on sign-in page
    @Test(priority = 3)
    public void testValidateInputConstraints() {
        System.out.println("[Priority 3] testValidateInputConstraints");
        driver.get("https://signin.ebay.com/signin/");
        WebElement emailField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("userid"))
        );
        Assert.assertTrue(emailField.isDisplayed(), "Email field must be visible");

        // Submit empty — should stay on sign-in page
        driver.findElement(By.id("signin-continue-btn")).click();
        Assert.assertTrue(driver.getCurrentUrl().contains("signin"), "Empty submit should stay on sign-in page");
        System.out.println("[Priority 3] PASSED");
    }

    // Priority 4 — last in sequence; stops at login page per instructions
    @Test(priority = 4)
    public void testSuccessfulSubmission() {
        System.out.println("[Priority 4] testSuccessfulSubmission");
        driver.get("https://signin.ebay.com/signin/");
        WebElement emailField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("userid"))
        );
        emailField.clear();
        emailField.sendKeys("testuser@example.com");
        Assert.assertEquals(emailField.getAttribute("value"), "testuser@example.com");
        System.out.println("[Priority 4] PASSED — stopped at login page as instructed");
    }

    // Disabled test — enabled=false stops it from running entirely.
    // Use when: feature is unimplemented, test is broken/flaky, or environment doesn't support it.
    @Test(enabled = false)
    public void testDisabledFeatureOne() {
        Assert.fail("This should never run.");
    }

    // Second disabled test
    @Test(enabled = false)
    public void testDisabledFeatureTwo() {
        Assert.fail("This should never run.");
    }

    // Conditional skip using SkipException — more flexible than enabled=false
    // because the decision is made at runtime based on a flag or condition.
    @Test(priority = 5)
    public void testConditionalSkip() {
        System.out.println("[Priority 5] testConditionalSkip");
        if (!featureEnabled) {
            throw new SkipException("Skipped: featureEnabled is false. Enable the flag to run this test.");
        }
        Assert.assertTrue(featureEnabled, "Feature should be enabled");
    }
}