package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {
    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        driver.get(BASE_URL + "/register");
        return this;
    }

    public void register(String username, String email, String password, String confirmPassword) {
        type(By.id("username"), username);
        type(By.id("email"), email);
        type(By.id("password"), password);
        type(By.id("confirmPassword"), confirmPassword);
        clickAndWaitReload(By.id("btn-register"));
    }
}
