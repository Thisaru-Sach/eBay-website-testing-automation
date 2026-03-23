package question01;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

public class ElementInteraction {

    static WebDriver driver;
    static WebDriverWait wait;

    public static void main(String[] args) {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            driver.get("https://www.ebay.com");
            System.out.println("=== Element Interaction Test ===\n");

            demonstrateLocatorStrategies();
            demonstrateElementInteractions();

        } finally {
            driver.quit();
            System.out.println("Browser closed successfully.");
        }
    }

    // ===========================================================
    // SECTION 3.1: LOCATOR STRATEGIES
    // ===========================================================
    static void demonstrateLocatorStrategies() {
        System.out.println("--- 3.1 Locator Strategy Implementation ---\n");

        // 1. ID LOCATOR
        // Explaination-ID is the preferred locator since unique per page, fastest browser lookup,
        // least brittle when layout changes.
        try {
            System.out.println("1. ID LOCATOR");
            WebElement searchBox = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("gh-ac"))
            );
            searchBox.clear();
            searchBox.sendKeys("laptop");
            System.out.println("[ID Locator] Found by id='gh-ac', value: " + searchBox.getAttribute("value"));
        } catch (Exception e) {
            System.out.println("[ID Locator] FAILED: " + e.getMessage());
        }

        // 2. NAME LOCATOR
        //name of the search bar- _nkw
        // Useful instance - Useful for form fields — the 'name' attribute is standard HTML for inputs.
        // Use when ID is absent but name is consistently set.
        try {
            System.out.println("2. NAME LOCATOR");
            WebElement searchByName = driver.findElement(By.name("_nkw"));
            searchByName.clear();
            searchByName.sendKeys("Air conditioner");
            System.out.println("[Name Locator] Found by name='_nkw', tag: " + searchByName.getTagName());
        } catch (Exception e) {
            System.out.println("[Name Locator] FAILED: " + e.getMessage());
        }

        // 3. CLASS NAME LOCATOR
        // Limitations- Not effective to uniquely call elements if many elements share the same class.
        try {
            System.out.println("3. CLASS NAME LOCATOR");
            WebElement logo = driver.findElement(By.className("gh-logo"));
            System.out.println("[ClassName Locator] Found by class='gh-logo', tag: " + logo.getTagName());
        } catch (Exception e) {
            System.out.println("[ClassName Locator] FAILED: " + e.getMessage());
        }

        // 4. CSS SELECTOR LOCATOR

        try {
            System.out.println("4. CSS SELECTOR LOCATOR");
            // Pattern 1 — Attribute selector [name='_nkw']: targets input whose name equals _nkw
            WebElement byAttr = driver.findElement(By.cssSelector("input[name='_nkw']"));
            System.out.println("[CSS Attribute] input[name='_nkw'] displayed: " + byAttr.isDisplayed());

            // Pattern 2 — Class selector .gh-search-btn: targets any element with that CSS class
            WebElement byClass = driver.findElement(By.cssSelector(".gh-search-button"));
            System.out.println("[CSS Class]  .gh-search-btn enabled: " + byClass.isEnabled());
        } catch (Exception e) {
            System.out.println("[CSS Locator] FAILED: " + e.getMessage());
        }

        // 5. XPATH LOCATOR
        try {
            System.out.println("5. XPATH LOCATOR");
            // Pattern 1 — Attribute: //input[@id='gh-ac']  → any input with id='gh-ac'
            WebElement byAttrXpath = driver.findElement(By.xpath("//input[@id='gh-ac']"));
            System.out.println("[XPath Attribute] //input[@id='gh-ac'] tag: " + byAttrXpath.getTagName());

            // Pattern 2 — text():    //a[text()='Electronics'] → <a> whose exact text is 'Electronics'
            List<WebElement> byText = driver.findElements(By.xpath("//a[text()='Electronics']"));
            System.out.println("[XPath text()]    'Electronics' links found: " + byText.size());

            // Pattern 3 — contains(): //li[contains(@class,'hl-cat-nav')] → partial class match
            List<WebElement> byContains = driver.findElements(
                    By.xpath("//button[contains(@type,'submit')]")
            );
            System.out.println("[XPath contains()] nav items found: " + byContains.size());
        } catch (Exception e) {
            System.out.println("[XPath Locator] FAILED: " + e.getMessage());
        }

        System.out.println();
    }

    // ===========================================================
    // SECTION 3.2: ELEMENT INTERACTION TECHNIQUES
    // ===========================================================
    static void demonstrateElementInteractions() {
        System.out.println("--- 3.2 Element Interaction Techniques ---\n");

        // 1. TEXT INPUT — sendKeys, clear, Keys.ENTER
        try {
            System.out.println("1. TEXT Input Operations");
            WebElement searchBox = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("gh-ac"))
            );
            // clear() removes any existing text before typing
            searchBox.clear();
            searchBox.sendKeys("camera");
            System.out.println("[sendKeys] Field 1: " + searchBox.getAttribute("value"));

            searchBox.clear();
            searchBox.sendKeys("phone");
            System.out.println("[clear+sendKeys] Field 1 re-entered: " + searchBox.getAttribute("value"));

            // Keys.ENTER simulates pressing the Enter key
            searchBox.sendKeys(Keys.ENTER);
            System.out.println("[Keys.ENTER] Search submitted");

            wait.until(ExpectedConditions.urlContains("sch"));
            driver.navigate().back();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gh-ac")));
        } catch (Exception e) {
            System.out.println("[Text Input] FAILED: " + e.getMessage());
        }

        // 2. DROPDOWN — selectByIndex, selectByValue, selectByVisibleText, getOptions
        try {

            System.out.println("2. DROPDOWN Interactions");
            Select select = new Select(
                    wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gh-cat")))
            );

            select.selectByIndex(1);
            System.out.println("[selectByIndex(1)]        : " + select.getFirstSelectedOption().getText());

            select.selectByValue("1");
            System.out.println("[selectByValue('1')]      : " + select.getFirstSelectedOption().getText());

            select.selectByVisibleText("Computers/Tablets & Networking");
            System.out.println("[selectByVisibleText]     : " + select.getFirstSelectedOption().getText());

            List<WebElement> options = select.getOptions();
            System.out.println("[getOptions] Total options: " + options.size());
            for (int i = 0; i < options.size(); i++) {
                System.out.println("  [" + i + "] " + options.get(i).getText());
            }
            System.out.println("[getCurrentlySelectedOption]  : " + select.getFirstSelectedOption().getText());
        } catch (Exception e) {
            System.out.println("[Dropdown] FAILED: " + e.getMessage());
        }

        // 3. CHECKBOXES — isSelected(), click to toggle, verify after
        //Moved to ebay advance search since there were no checkboxes to be found in the landing pge.
        try {
            System.out.println("3. CHECKBOXES/Radio button handlling");
            driver.get("https://www.ebay.com/sch/ebayadvsearch");
            wait.until(ExpectedConditions.titleContains("Advanced Search"));

            List<WebElement> checkboxes = driver.findElements(By.cssSelector("input[type='checkbox']"));
            if (checkboxes.size() >= 2) {
                WebElement cb1 = checkboxes.getFirst();
                System.out.println("[Checkbox 1] Before: " + cb1.isSelected());
                if (!cb1.isSelected()) cb1.click();
                System.out.println("[Checkbox 1] After : " + cb1.isSelected());

                WebElement cb2 = checkboxes.get(1);
                System.out.println("[Checkbox 2] Before: " + cb2.isSelected());
                if (!cb2.isSelected()) cb2.click();
                System.out.println("[Checkbox 2] After : " + cb2.isSelected());
            }
        } catch (Exception e) {
            System.out.println("[Checkbox] FAILED: " + e.getMessage());
        }

        // 4. BUTTON CLICKING — two different locator strategies
        try {
            // Button 1: CSS selector
            System.out.println("4. BUTTON CLICKING");
            WebElement submitBtn = driver.findElement(By.cssSelector(".adv-form__actions button[type='submit']"));
            System.out.println("[Button 1 - CSS]   Submit button enabled: " + submitBtn.isEnabled());
            submitBtn.click();
            wait.until(ExpectedConditions.urlContains("categories"));
            System.out.println("[Button 1] Clicked submit — navigated to: " + driver.getCurrentUrl());

            //Adding a human-like delay before navigating back to avoid bot detection
            Thread.sleep(3000);

            // Immediately calling back() triggered bot detection. Therefore, calling the
            driver.get("https://www.ebay.com");
            wait.until(ExpectedConditions.titleContains("eBay"));

            // Button 2: XPath
            try {
                WebElement pauseBtn = driver.findElement(By.xpath("//button[contains(@aria-label,'Pause')]"));
                System.out.println("[Button 2 - XPath] Reset button displayed: " + pauseBtn.isDisplayed());
                pauseBtn.click();
                System.out.println("[Button 2] Clicked carousel pause");
            } catch (Exception e) {
                System.out.println("[Button 2] Pause button not found: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("[Button Click] FAILED: " + e.getMessage());
        }

        // 5. TEXT EXTRACTION — getText(), getAttribute()
        try {
            System.out.println("5. TEXT EXTRACTION");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gh-ac")));
            System.out.println("--- 5. Text Extraction & Attribute Reading ---\n");

            // ============================================================
            // PART 1: Extract text using getText() — 3 different elements
            // ============================================================

            // getText() — Element 1: Sign-in link
            WebElement signIn = driver.findElement(By.xpath("//a[contains(@href,'signin')]"));
            String signInText = signIn.getText();
            System.out.println("[getText] Sign-in link text     : " + signInText);

            // getText() — Element 2: First nav category
            WebElement firstNav = driver.findElement(By.cssSelector(".vl-flyout-nav__link-container"));
            String firstNavText = firstNav.getText();
            System.out.println("[getText] First nav category    : " + firstNavText);

            // getText() — Element 3: Cart link
            WebElement dropDown = driver.findElement(By.cssSelector(".gh-categories__title"));
            String dropDownText = dropDown.getText();
            System.out.println("[getText] Drop Down text       : " + dropDownText);

            // ============================================================
            // PART 2: Extract attribute values using getAttribute()
            // ============================================================

            // getAttribute() — search box placeholder
            WebElement searchBox = driver.findElement(By.id("gh-ac"));
            String placeholder = searchBox.getAttribute("placeholder");
            System.out.println("\n[getAttribute] Search placeholder  : " + placeholder);

            // getAttribute() — search box name attribute
            String searchName = searchBox.getAttribute("name");
            System.out.println("[getAttribute] Search input name   : " + searchName);

            // getAttribute() — logo href (the anchor wrapping the logo)
            WebElement logoLink = driver.findElement(By.cssSelector("#gh-logo"));
            String ariaLabelledby = logoLink.getAttribute("aria-labelledby");
            System.out.println("[getAttribute] Logo aria-labelledby      : " + ariaLabelledby);

            // ============================================================
            // PART 3: Compare extracted values with expected values
            // ============================================================
            System.out.println("\n[Comparison] Validation Results:");

            // Comparison 1: Sign-in text
            String expectedSignIn = "Sign in";
            boolean signInMatch = expectedSignIn.equalsIgnoreCase(signInText.trim());
            System.out.println("  Sign-in text     : " + (signInMatch ? "PASSED" : "FAILED")
                    + " — expected='" + expectedSignIn + "', actual='" + signInText.trim() + "'");

            // Comparison 2: First nav category
            String expectedFirstNav = "Saved";
            boolean navMatch = expectedFirstNav.equalsIgnoreCase(firstNavText.trim());
            System.out.println("  First nav item   : " + (navMatch ? "PASSED" : "FAILED")
                    + " — expected='" + expectedFirstNav + "', actual='" + firstNavText.trim() + "'");

            // Comparison 3: Search placeholder
            String expectedPlaceholder = "Search for anything";
            boolean placeholderMatch = expectedPlaceholder.equalsIgnoreCase(placeholder.trim());
            System.out.println("  Placeholder text : " + (placeholderMatch ? "PASSED" : "FAILED")
                    + " — expected='" + expectedPlaceholder + "', actual='" + placeholder.trim() + "'");

            // Comparison 4: Search box name attribute
            String expectedName = "_nkw";
            boolean nameMatch = expectedName.equals(searchName);
            System.out.println("  Search name attr : " + (nameMatch ? "PASSED" : "FAILED")
                    + " — expected='" + expectedName + "', actual='" + searchName + "'");

            // Overall result
            boolean allPassed = signInMatch && navMatch && placeholderMatch && nameMatch;
            System.out.println("\n[Result] " + (allPassed
                    ? "All comparisons PASSED."
                    : "One or more comparisons FAILED."));

        } catch (Exception e) {
            System.out.println("[Text Extraction] FAILED: " + e.getMessage());
        }

        System.out.println("\nElement Interaction Test COMPLETED.");
    }
}