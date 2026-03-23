package question02;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;

public class ParameterizedTest {

    WebDriver driver;
    WebDriverWait wait;
    String browser;
    String baseURL;

    // @Parameters reads values from <parameter> tags in testng.xml
    @BeforeClass
    @Parameters({"browser", "baseURL"})
    public void setUpClass(String browser, String baseURL) {
        this.browser = browser;
        this.baseURL = baseURL;
        System.out.println("\n[Param] Browser=" + browser + " | URL=" + baseURL);

        if ("chrome".equalsIgnoreCase(browser)) {
            driver = new ChromeDriver();
        } else {
            throw new RuntimeException("Browser '" + browser + "' not configured. Use 'chrome'.");
        }
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterClass
    public void tearDownClass() {
        if (driver != null) driver.quit();
    }

    @Test
    public void testNavigateToBaseURL() {
        System.out.println("\n[Param] testNavigateToBaseURL — " + baseURL);
        driver.get(baseURL);
        wait.until(ExpectedConditions.titleContains("eBay"));
        Assert.assertTrue(driver.getTitle().contains("eBay"), "Title must contain 'eBay'");
        System.out.println("[Param] testNavigateToBaseURL PASSED");
    }

    // @Parameters injects testng.xml values directly into the method
    @Test
    @Parameters({"username", "password"})
    public void testLoginPageWithParameters(String username, String password) {
        System.out.println("\n[Param] testLoginPageWithParameters — user: " + username);
        driver.get("https://signin.ebay.com/signin/");
        WebElement emailField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("userid"))
        );
        emailField.clear();
        emailField.sendKeys(username);
        Assert.assertEquals(emailField.getAttribute("value"), username, "Email field must contain: " + username);
        System.out.println("[Param] Stopping at login page as per instructions. PASSED.");
    }
}