package question02;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;

public class DataProviderTest {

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

    // DataProvider supplies rows of data; the test method runs once per row.
    // Columns: [searchTerm, expectedCategory, shouldFindResults]
    @DataProvider(name = "searchTerms")
    public Object[][] provideSearchTerms() {
        return new Object[][] {
                { "laptop",         "Electronics",         true  },
                { "shoes",          "Fashion",             true  },
                { "headphones",     "Electronics",         true  },
                { "vintage camera", "Cameras & Photo",     true  },
                { "",               "All Categories",      false },
        };
    }

    @Test(dataProvider = "searchTerms")
    public void testSearchWithDataProvider(String searchTerm, String expectedCategory, boolean shouldFindResults) {
        System.out.println("\n[DataProvider] Term='" + searchTerm + "' | Category=" + expectedCategory + " | ExpectResults=" + shouldFindResults);

        WebElement searchBox = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("gh-ac"))
        );
        searchBox.clear();

        if (!searchTerm.isEmpty()) {
            searchBox.sendKeys(searchTerm);
            Assert.assertEquals(searchBox.getAttribute("value"), searchTerm,
                    "Search box must contain: " + searchTerm);
            System.out.println("  Entered and verified: " + searchTerm);
        }

        searchBox.sendKeys(Keys.ENTER);

        if (shouldFindResults) {
            try {
                WebElement results = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(By.id("srp-river-results"))
                );
                Assert.assertTrue(results.isDisplayed(), "Results must be visible for: " + searchTerm);
                System.out.println("  Results displayed: YES");

                try {
                    String countText = driver.findElement(
                            By.cssSelector(".srp-controls__count-heading")
                    ).getText();
                    System.out.println("  Count: " + countText);
                } catch (Exception ignored) {}

            } catch (Exception e) {
                Assert.fail("Expected results for '" + searchTerm + "' but none appeared.");
            }
        } else {
            System.out.println("  Empty search submitted — no results expected.");
        }

        System.out.println("  Run for '" + searchTerm + "' DONE.");
    }
}