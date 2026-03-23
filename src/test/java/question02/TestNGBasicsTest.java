package question02;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;
import java.util.ArrayList;
import java.util.List;

import java.time.Duration;

public class TestNGBasicsTest {

    WebDriver driver;
    WebDriverWait wait;
    private static final String BASE_URL = "https://www.ebay.com";

    // Runs ONCE before all test methods — ideal for expensive setup like creating WebDriver
    @BeforeClass
    public void setUpClass() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        System.out.println("@BeforeClass: Setting up test environment");
    }

    // Runs ONCE after all test methods — close the browser here
    @AfterClass
    public void tearDownClass() {
        System.out.println("@AfterClass: Cleaning up test environment");
        if (driver != null) {
            driver.quit();
            System.out.println("@AfterClass: Browser closed successfully");
        }
    }

    // Runs before EACH @Test — navigate to a fresh starting state
    @BeforeMethod
    public void setUp() {
        System.out.println("@BeforeMethod: Preparing for test");
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.titleContains("eBay"));
    }

    // Runs after EACH @Test — lightweight cleanup
    @AfterMethod
    public void tearDown() {
        System.out.println("@AfterMethod: Cleaning up after test");
        driver.manage().deleteAllCookies();
        System.out.println("=========================================================");
    }

    @Test
    public void testNavigation() {
        System.out.println("Executing: testNavigation");
        String title = driver.getTitle();
        Assert.assertTrue(title.contains("eBay"), "Title must contain 'eBay'. Actual: " + title);
        Assert.assertTrue(driver.getCurrentUrl().contains("ebay.com"), "URL must contain 'ebay.com'");
        System.out.println("testNavigation PASSED");
    }

    @Test
    public void testSearchFunctionality() {
        System.out.println("Executing: testSearchFunctionality");

        // 1. Search box checks
        WebElement searchBox = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("gh-ac"))
        );
        Assert.assertTrue(searchBox.isDisplayed(), "Search box must be visible");
        Assert.assertTrue(searchBox.isEnabled(),   "Search box must be enabled");

        // 2. Search button — located by type/role, not by class name
        //    button[type='submit'] inside the search form is stable across eBay redesigns
        WebElement searchBtn = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("form#gh-f button[type='submit']")
                )
        );
        Assert.assertTrue(searchBtn.isDisplayed(), "Search button must be visible");
        Assert.assertTrue(searchBtn.isEnabled(),   "Search button must be enabled");

        System.out.println("testSearchFunctionality PASSED");
    }

    @Test
    public void testPageElements() {
        System.out.println("Executing: testPageElements");

        // 1. Category dropdown
        WebElement categoryMenu = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("gh-cat"))
        );
        Assert.assertNotNull(categoryMenu, "Category dropdown must be present");
        Assert.assertTrue(categoryMenu.isDisplayed(), "Category dropdown must be visible");
        Assert.assertTrue(categoryMenu.isEnabled(),   "Category dropdown must be enabled");
        System.out.println("  [Category Menu] PASSED — visible and enabled");

        // 2. Sign-in link
        WebElement signInLink = driver.findElement(
                By.xpath("//a[contains(text(),'Sign in') or contains(@href,'signin')]")
        );
        Assert.assertTrue(signInLink.isDisplayed(), "Sign in link must be visible");

        // 3. eBay logo
        WebElement logo = driver.findElement(By.cssSelector(".gh-logo"));
        Assert.assertTrue(logo.isDisplayed(), "eBay logo must be visible");

        // 4. Navigation links — gh-nav-link
        // -------------------------------------------------------
        // Collect all nav links
        List<WebElement> navLinks = driver.findElements(By.cssSelector(".gh-nav-link"));

        // Assert at least one nav link exists
        Assert.assertFalse(navLinks.isEmpty(), "Navigation links must be present on the page");
        System.out.println("\n  [Nav Links] Total found: " + navLinks.size());

        // Expected nav link labels — adjust if eBay changes their nav
        List<String> expectedNavLabels = List.of("Deals", "Brand Outlet", "Gift Cards","Help & Contact","Sell");

        // Assert each expected label exists in the actual nav links
        // Collect all actual nav link texts into a list for comparison
        List<String> actualNavTexts = new ArrayList<>();
        for (WebElement link : navLinks) {
            String text = link.getText().trim();
            if (!text.isEmpty()) {
                actualNavTexts.add(text);
            }
        }

        // Check each expected label is present
        System.out.println("\n  [Nav Links] Validation:");
        for (String expected : expectedNavLabels) {
            boolean found = actualNavTexts.stream()
                    .anyMatch(actual -> actual.equalsIgnoreCase(expected));
            Assert.assertTrue(found, "Expected nav link not found: '" + expected + "'");
        }

        System.out.println("\ntestPageElements PASSED");
    }
}