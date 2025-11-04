package XMLParser;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * scrape die Open data website nach allen links
 * @author
 */
public class WebScraper {

    private static final String URL = "https://www.bundestag.de/services/opendata";

    /**
     * mit Chromedriver Bundestagwbesite nach allen protokoll links scrapen
     */
    public Set<String> scrapeBundestagWebsite(){
        System.out.println("Scraping Bundestag Website");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        WebDriver driver = new ChromeDriver(options);

        driver.get(URL);
        Set<String> allLinks = new HashSet<>();
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10)); // Wartet bis das Element geladen wird
            WebElement section = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("mod866354")));

            boolean hasNextPage = true;
            while (hasNextPage) {
                List<WebElement> links = section.findElements(By.cssSelector("a.bt-link-dokument[href$='.xml']")); // XML-Links extrahieren

                for (WebElement link : links) {
                    String href = link.getAttribute("href");
                    allLinks.add(href);
                    //System.out.println("Gefundener Link: " + href);
                }
                Thread.sleep(3000);

                try {
                    Actions actions = new Actions(driver);
                    WebElement nextButton = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".slick-next.slick-arrow"))); // rechte pfeil
                    actions.moveToElement(nextButton).click().perform();
                    Thread.sleep(2000);
                } catch (Exception e) {
                    System.out.println("Button nicht mehr verfügbar oder nicht klickbar.");
                    hasNextPage = false;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println(allLinks);
        driver.quit();

    return allLinks;
    }
}
