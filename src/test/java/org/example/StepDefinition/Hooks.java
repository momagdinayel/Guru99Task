package org.example.StepDefinition;


import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.openqa.selenium.Alert;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.File;
import java.util.*;
import java.time.Duration;

public class Hooks {
    public static WebDriver driver;
    @Before
    public void openBrowser()
    {
        ChromeOptions option=new ChromeOptions();
        option.addExtensions(new File("app.crx"));
        // Run headless in CI with: mvn verify -Dheadless=true
        boolean headless=Boolean.parseBoolean(System.getProperty("headless","false"));
        if(headless)
        {
            option.addArguments("--headless=new","--window-size=1920,1080");
        }
        driver= new ChromeDriver(option);
        if(!headless)
        {
            driver.manage().window().maximize();
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(8));
        ArrayList<String> tab=new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(tab.get(0));
        String main=driver.getWindowHandle();
        for(String child:tab)
        {
            if(!child.equalsIgnoreCase(main))
            {
                driver.switchTo().window(child);
                driver.close();
            }
        }
        driver.switchTo().window(main);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
    }
    /**
     * Guru99 demo pages sometimes show third-party ad / consent / newsletter overlays
     * (Google vignette, ConvertBox, cross-origin ad iframes) that can intercept clicks.
     * The bundled ad-block extension catches most of them; this removes whatever is left.
     * It only touches elements that are not part of the Guru99 page itself, so no locator
     * or assertion is affected.
     */
    public static void dismissAdOverlays()
    {
        ((JavascriptExecutor) driver).executeScript(
                "document.querySelectorAll('ins.adsbygoogle, [id^=\"aswift\"], [id*=\"google_vignette\"], .cb-container, [id^=\"cb-\"], .fc-consent-root')"
              + "  .forEach(function(e){ e.remove(); });"
              + "document.querySelectorAll('iframe').forEach(function(f){"
              + "  try { if (f.src && new URL(f.src, location.href).hostname.indexOf('guru99.com') === -1) { f.remove(); } } catch (err) {}"
              + "});");
    }
    /** Waits for the JavaScript alert the page raises after a submit, instead of reading it immediately. */
    public static Alert waitForAlert()
    {
        return new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.alertIsPresent());
    }
    @After
    public static void closeBrowser()
    {

        driver.quit();
    }
}
