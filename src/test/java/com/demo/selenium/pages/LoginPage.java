package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By btnLogin = By.id("btn-login");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(BASE_URL + "/login");
        return this;
    }

    public void login(String user, String pass) {
        type(username, user);
        type(password, pass);
        clickAndWaitReload(btnLogin);
    }

    /** Dang nhap va tra ve trang san pham. */
    public ProductPage loginAs(String user, String pass) {
        open().login(user, pass);
        return new ProductPage(driver).waitLoaded();
    }

    public boolean isDisplayed() {
        return !driver.findElements(btnLogin).isEmpty();
    }
}
