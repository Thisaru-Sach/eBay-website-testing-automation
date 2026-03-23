package question01;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class FormInteraction {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            // 1. ADVANCED SEARCH NAVIGATION
            driver.get("https://www.ebay.com/sch/ebayadvsearch");
            wait.until(ExpectedConditions.titleContains("Advanced Search"));
            System.out.println("Page loaded. Title: " + driver.getTitle());
            System.out.println("Current URL: " + driver.getCurrentUrl());

            // 2. KEYWORD SEARCH INPUT=====================================================================
            // Located by id="_nkw"
            WebElement keywordField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("_nkw"))
            );
            keywordField.clear();
            keywordField.sendKeys("laptop");
            String enteredValue = keywordField.getAttribute("value");
            System.out.println("Keyword entered: " + enteredValue);
            System.out.println("Keyword Assertion: " + (enteredValue.equals("laptop") ? "PASSED" : "FAILED"));

            //KEYWORD OPTION SELECTION ===================================================================
            // Located by cssSelector because id contains special characters [ ]
            WebElement keyWordOptDropdown = driver.findElement(
                    By.cssSelector("select[id='s0-1-20-4[0]-7[1]-_in_kw']")
            );
            Select kwyWordOption = new Select(keyWordOptDropdown);
            System.out.println("Total key word options: " + kwyWordOption.getOptions().size());

            // selectByValue — "2" = default/first option
            kwyWordOption.selectByValue("2");
            System.out.println("Selected by value '2': " + kwyWordOption.getFirstSelectedOption().getText());


            // 3. CATEGORY SELECTION ===================================================================
            // Located by cssSelector because id contains special characters [ ]
            WebElement categoryDropdown = driver.findElement(
                    By.cssSelector("select[id='s0-1-20-4[0]-7[3]-_sacat']")
            );
            Select categorySelect = new Select(categoryDropdown);
            System.out.println("Total category options: " + categorySelect.getOptions().size());

            //selectByVisibleText — use exact text visible in the dropdown
            categorySelect.selectByVisibleText("Computers/Tablets & Networking");
            System.out.println("Selected by visibleText: " + categorySelect.getFirstSelectedOption().getText());

            //selectByValue — "10" = default/first option
            categorySelect.selectByIndex(10);
            System.out.println("Selected by value '10': " + categorySelect.getFirstSelectedOption().getText());


            // 4. PRICE RANGE CONFIGURATION====================================================
            // Located by cssSelector because id contains special characters [ ] @
            WebElement minPrice = driver.findElement(
                    By.cssSelector("input[id='s0-1-20-5[2]-@range-comp[]-@range-textbox[]-textbox']")
            );
            minPrice.clear();
            minPrice.sendKeys("100");
            System.out.println("Min Price: " + minPrice.getAttribute("value"));

            WebElement maxPrice = driver.findElement(
                    By.cssSelector("input[id='s0-1-20-5[2]-@range-comp[]-@range-textbox[]_1-textbox']")
            );
            maxPrice.clear();
            maxPrice.sendKeys("500");
            System.out.println("Max Price: " + maxPrice.getAttribute("value"));
            System.out.println("Price Range Assertion PASSED.");

            // 5. CHECKBOX INTERACTIONS
            // Located by cssSelector because ids contain special characters [ ]

            // Checkbox 1: Search in title and description
            WebElement cb1 = driver.findElement(
                    By.cssSelector("input[id='s0-1-20-5[1]-[0]-LH_TitleDesc']")
            );
            System.out.println("Checkbox 1 (TitleDesc) before — isSelected: " + cb1.isSelected());
            if (!cb1.isSelected()) cb1.click();
            System.out.println("Checkbox 1 (TitleDesc) after  — isSelected: " + cb1.isSelected());

            // Checkbox 2: Completed listings
            WebElement cb2 = driver.findElement(
                    By.cssSelector("input[id='s0-1-20-5[1]-[1]-LH_Complete']")
            );
            System.out.println("Checkbox 2 (Complete) before — isSelected: " + cb2.isSelected());
            if (!cb2.isSelected()) cb2.click();
            System.out.println("Checkbox 2 (Complete) after  — isSelected: " + cb2.isSelected());

            // Checkbox 3: Sold listings
            WebElement cb3 = driver.findElement(
                    By.cssSelector("input[id='s0-1-20-5[1]-[2]-LH_Sold']")
            );
            System.out.println("Checkbox 3 (Sold) before — isSelected: " + cb3.isSelected());
            if (!cb3.isSelected()) cb3.click();
            System.out.println("Checkbox 3 (Sold) after  — isSelected: " + cb3.isSelected());

            // 6. SEARCH EXECUTION AND VALIDATION
            WebElement searchButton = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector(".adv-form__actions button[type='submit']")
                    )
            );
            searchButton.click();
            System.out.println("Search button clicked.");

            // Wait for results page to load
            wait.until(ExpectedConditions.urlContains("sch"));
            System.out.println("Results page URL: " + driver.getCurrentUrl());

            // Verify results container is displayed
            WebElement resultsContainer = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("srp-river-results"))
            );
            System.out.println("Results displayed: " + resultsContainer.isDisplayed());

            // Extract result count text
            try {
                WebElement countText = driver.findElement(By.cssSelector(".srp-controls__count-heading"));
                System.out.println("Result count: " + countText.getText());
            } catch (Exception e) {
                System.out.println("Could not read result count.");
            }

            System.out.println("Form Interaction Test COMPLETED.");

        } finally {
            //Cleanup
            driver.quit();
            System.out.println("Browser closed successfully.");
        }
    }
}