package question02;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;

import java.time.Duration;

public class AssertionsTest {

    WebDriver driver;
    WebDriverWait wait;
    private static final String BASE_URL = "https://www.ebay.com";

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

    // ================================================================
    // HARD ASSERTIONS — execution STOPS at first failure
    // ================================================================

    // Hard Assert Test 1 — assertEquals on page title
    // assertEquals(actual, expected, message)
    // Stops immediately if title does not exactly match
    @Test
    public void testHardAssert_PageTitle() {
        System.out.println("\n[Hard Assert 1] testHardAssert_PageTitle");

        String actualTitle   = driver.getTitle();
        String expectedTitle = "Electronics, Cars, Fashion, Collectibles & More | eBay";

        // assertEquals: fails immediately if actual != expected
        // Lines BELOW this will NOT execute if this fails
        Assert.assertEquals(actualTitle, expectedTitle,
                "Page title mismatch — actual: " + actualTitle);
        System.out.println("  assertEquals PASSED — title: " + actualTitle);

        // assertTrue: title must contain brand name
        Assert.assertTrue(actualTitle.contains("eBay"),
                "Title must contain 'eBay'");
        System.out.println("  assertTrue  PASSED — title contains 'eBay'");

        // assertFalse: title must not be blank
        Assert.assertFalse(actualTitle.isEmpty(),
                "Title must not be empty");
        System.out.println("  assertFalse PASSED — title is not empty");

        System.out.println("[Hard Assert 1] PASSED\n");
    }

    // Hard Assert Test 2 — assertEquals on search box attributes
    // Demonstrates execution stops at first failure
    @Test
    public void testHardAssert_SearchBoxAttributes() {
        System.out.println("\n[Hard Assert 2] testHardAssert_SearchBoxAttributes");

        WebElement searchBox = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("gh-ac"))
        );

        // assertEquals: verify placeholder text exactly
        String actualPlaceholder   = searchBox.getAttribute("placeholder");
        String expectedPlaceholder = "Search for anything";
        Assert.assertEquals(actualPlaceholder, expectedPlaceholder,
                "Placeholder mismatch — actual: " + actualPlaceholder);
        System.out.println("  assertEquals PASSED — placeholder: " + actualPlaceholder);

        // assertEquals: verify input type attribute
        String actualType   = searchBox.getAttribute("type");
        String expectedType = "text";
        Assert.assertEquals(actualType, expectedType,
                "Input type mismatch — actual: " + actualType);
        System.out.println("  assertEquals PASSED — type: " + actualType);

        // assertTrue: search box must be visible
        Assert.assertTrue(searchBox.isDisplayed(),
                "Search box must be displayed");
        System.out.println("  assertTrue  PASSED — search box is displayed");

        // assertFalse: search box must NOT be pre-selected
        Assert.assertFalse(searchBox.isSelected(),
                "Search box must not be pre-selected");
        System.out.println("  assertFalse PASSED — search box is not selected");

        System.out.println("[Hard Assert 2] PASSED\n");
    }

    // Hard Assert Test 3 — assertEquals on URL
    // If assertEquals fails here, assertTrue below is NEVER reached
    @Test
    public void testHardAssert_URL() {
        System.out.println("\n[Hard Assert 3] testHardAssert_URL");

        String actualUrl   = driver.getCurrentUrl();
        String expectedUrl = "https://www.ebay.com/";

        // assertEquals: URL must match exactly
        // *** EXECUTION STOPS HERE if this fails ***
        Assert.assertEquals(actualUrl, expectedUrl,
                "URL mismatch — actual: " + actualUrl);
        System.out.println("  assertEquals PASSED — URL: " + actualUrl);

        // These lines only run if assertEquals above PASSED
        Assert.assertTrue(actualUrl.contains("ebay.com"),
                "URL must contain ebay.com");
        System.out.println("  assertTrue  PASSED — URL contains 'ebay.com'");

        Assert.assertFalse(actualUrl.contains("signin"),
                "Home page URL must not contain 'signin'");
        System.out.println("  assertFalse PASSED — URL does not contain 'signin'");

        System.out.println("[Hard Assert 3] PASSED\n");
    }

    // ================================================================
    // SOFT ASSERTIONS — execution CONTINUES even after failures
    // All failures are collected and reported together at assertAll()
    // ================================================================

    // Soft Assert Test 1 — multiple page element checks
    // Even if Check 2 fails, Checks 3 and 4 still run
    @Test
    public void testSoftAssert_PageElements() {
        System.out.println("\n[Soft Assert 1] testSoftAssert_PageElements");

        // Always create a NEW SoftAssert per test method — never share between tests
        SoftAssert softAssert = new SoftAssert();

        // Check 1 — title contains eBay (likely PASSES)
        String title = driver.getTitle();
        softAssert.assertTrue(title.contains("eBay"),
                "Check 1 FAILED: Title must contain 'eBay'. Actual: " + title);
        System.out.println("  Check 1 evaluated — title: " + title);

        // Check 2 — assertEquals on title (deliberately wrong to show soft assert continues)
        softAssert.assertEquals(title, "INTENTIONALLY_WRONG_TITLE",
                "Check 2 FAILED: This is intentionally wrong to demonstrate soft assert continues");
        System.out.println("  Check 2 evaluated — assertEquals with wrong expected (will fail)");

        // Check 3 — URL check (still runs even though Check 2 failed)
        String url = driver.getCurrentUrl();
        softAssert.assertTrue(url.contains("ebay.com"),
                "Check 3 FAILED: URL must contain 'ebay.com'. Actual: " + url);
        System.out.println("  Check 3 evaluated — URL: " + url);

        // Check 4 — search box visibility (still runs)
        try {
            WebElement searchBox = driver.findElement(By.id("gh-ac"));
            softAssert.assertTrue(searchBox.isDisplayed(),
                    "Check 4 FAILED: Search box must be visible");
            softAssert.assertFalse(searchBox.isSelected(),
                    "Check 5 FAILED: Search box must not be selected");
            System.out.println("  Check 4 & 5 evaluated — search box found");
        } catch (Exception e) {
            softAssert.fail("Check 4 FAILED: Search box not found — " + e.getMessage());
        }

        // CRITICAL: assertAll() triggers the actual test failure with ALL collected failures
        // Without this line, failures above are silently ignored and test shows as PASSED
        System.out.println("  Calling assertAll() — reporting all collected failures...");
        softAssert.assertAll();

        System.out.println("[Soft Assert 1] COMPLETED\n");
    }

    // Soft Assert Test 2 — sign-in page checks
    // Demonstrates collecting failures across page navigation
    @Test
    public void testSoftAssert_SignInPage() {
        System.out.println("\n[Soft Assert 2] testSoftAssert_SignInPage");

        SoftAssert softAssert = new SoftAssert();

        driver.get("https://signin.ebay.com/signin/");

        // Check 1 — URL contains signin
        String url = driver.getCurrentUrl();
        softAssert.assertTrue(url.contains("signin"),
                "Check 1 FAILED: URL must contain 'signin'. Actual: " + url);
        System.out.println("  Check 1 evaluated — URL: " + url);

        // Check 2 — assertEquals on page title
        String actualTitle   = driver.getTitle();
        String expectedTitle = "Sign in or Register | eBay";
        softAssert.assertEquals(actualTitle, expectedTitle,
                "Check 2 FAILED: Sign-in title mismatch. Actual: " + actualTitle);
        System.out.println("  Check 2 evaluated — title: " + actualTitle);

        // Check 3 & 4 — email field exists and is usable
        try {
            WebElement emailField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("userid"))
            );
            softAssert.assertTrue(emailField.isDisplayed(),
                    "Check 3 FAILED: Email field must be visible");
            softAssert.assertTrue(emailField.isEnabled(),
                    "Check 4 FAILED: Email field must be enabled");

            // assertEquals on input type
            String fieldType = emailField.getAttribute("type");
            softAssert.assertEquals(fieldType, "text",
                    "Check 5 FAILED: Email field type mismatch. Actual: " + fieldType);

            System.out.println("  Check 3, 4 & 5 evaluated — email field found, type: " + fieldType);
        } catch (Exception e) {
            softAssert.fail("Check 3/4/5 FAILED: Email field issue — " + e.getMessage());
        }

        // Check 6 — title not empty
        softAssert.assertFalse(driver.getTitle().isEmpty(),
                "Check 6 FAILED: Sign-in page title must not be empty");
        System.out.println("  Check 6 evaluated — title not empty");

        // CRITICAL: Without assertAll(), ALL soft assertion failures are silently swallowed
        System.out.println("  Calling assertAll() — reporting all collected failures...");
        softAssert.assertAll();

        System.out.println("[Soft Assert 2] COMPLETED\n");
    }
}
