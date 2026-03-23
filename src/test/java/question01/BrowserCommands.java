package question01;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import java.time.Duration;

public class BrowserCommands {
    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        try {
            driver.get("https://www.ebay.com");
            Assert.assertTrue(driver.getCurrentUrl().contains("ebay.com"), "URL Verification Failed!");

            // 3. Extraction
            String title = driver.getTitle();
            System.out.println("=== Browser Commands Test ===");
            System.out.println("Page Title: " + title);
            System.out.println("Title Length: " + title.length() + " characters");
            System.out.println("Current URL: " + driver.getCurrentUrl());
            System.out.println("Page Source Length: " + driver.getPageSource().length());

        } finally {
            // 4. Cleanup
            driver.quit();
            System.out.println("Browser closed successfully.");
        }
    }
}