package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Ham dung chung cho moi Page Object. */
public abstract class BasePage {
    public static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void type(By by, String text) {
        WebElement el = visible(by);
        el.clear();
        el.sendKeys(text);
    }

    /** Bam nut/link roi cho trang cu bi thay the (tranh assert truoc khi trang moi tai xong). */
    protected void clickAndWaitReload(WebElement el) {
        WebElement oldPage = driver.findElement(By.tagName("html"));
        el.click();
        // Chrome moi bao "Node ... does not belong to the document" thay vi StaleElementReference -> coi moi loi la trang cu da mat
        wait.until(d -> {
            try {
                oldPage.isEnabled();
                return false;
            } catch (WebDriverException gone) {
                return true;
            }
        });
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    protected void clickAndWaitReload(By by) {
        clickAndWaitReload(driver.findElement(by));
    }

    protected String textIfPresent(By by) {
        List<WebElement> els = driver.findElements(by);
        return els.isEmpty() ? "" : els.get(0).getText();
    }

    public String errorMessage() {
        return textIfPresent(By.id("error-msg"));
    }

    public String successMessage() {
        return textIfPresent(By.id("success-msg"));
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }
}
