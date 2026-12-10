package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ProductPage extends BasePage {
    private final By welcome = By.id("welcome-user");
    private final By tableRows = By.cssSelector("#product-table tbody tr");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public ProductPage open() {
        driver.get(BASE_URL + "/products");
        return this;
    }

    public ProductPage waitLoaded() {
        visible(welcome);
        return this;
    }

    public String welcomeText() {
        return visible(welcome).getText();
    }

    /** Dien form va bam Luu (dung cho ca them moi va cap nhat). */
    public void fillAndSave(String code, String name, String price, String quantity, String category) {
        type(By.id("product-code"), code);
        type(By.id("product-name"), name);
        type(By.id("product-price"), price);
        type(By.id("product-quantity"), quantity);
        type(By.id("product-category"), category);
        clickAndWaitReload(By.id("btn-save"));
    }

    public void search(String keyword) {
        type(By.id("search-input"), keyword);
        clickAndWaitReload(By.id("btn-search"));
    }

    private By row(String code) {
        return By.cssSelector("#product-table tr[data-product-code='" + code + "']");
    }

    public boolean hasProduct(String code) {
        return !driver.findElements(row(code)).isEmpty();
    }

    /** Text cua cot "Ten san pham" trong dong co ma = code. */
    public String productName(String code) {
        List<WebElement> cells = driver.findElement(row(code)).findElements(By.tagName("td"));
        return cells.get(2).getText();
    }

    public int rowCount() {
        return driver.findElements(tableRows).size();
    }

    public List<String> allCodes() {
        return driver.findElements(tableRows).stream().map(r -> r.getAttribute("data-product-code")).toList();
    }

    public void clickEdit(String code) {
        clickAndWaitReload(driver.findElement(row(code)).findElement(By.cssSelector(".btn-edit")));
        visible(By.id("product-code"));
    }

    public void clickDelete(String code) {
        clickAndWaitReload(driver.findElement(row(code)).findElement(By.cssSelector(".btn-delete")));
    }

    public void logout() {
        clickAndWaitReload(By.id("btn-logout"));
    }
}
