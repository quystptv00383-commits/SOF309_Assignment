package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_04: Dang nhap thanh cong -> sang /products, thay #welcome-user")
    void loginSuccess() {
        ProductPage products = new LoginPage(driver).loginAs("admin", "Admin@123");

        assertTrue(products.currentUrl().endsWith("/products"));
        assertEquals("Xin chao, admin", products.welcomeText());
    }

    @Test
    @DisplayName("TC_SE_05: Sai mat khau -> o lai trang login, bao loi")
    void loginWrongPassword() {
        LoginPage page = new LoginPage(driver).open();
        page.login("admin", "Sai@123");

        assertEquals("Mat khau khong chinh xac", page.errorMessage());
        assertTrue(page.isDisplayed());
    }

    @Test
    @DisplayName("TC_SE_06: Tai khoan bi khoa -> bao loi")
    void loginLockedUser() {
        LoginPage page = new LoginPage(driver).open();
        page.login("lockeduser", "Lock@123");

        assertEquals("Tai khoan da bi khoa", page.errorMessage());
    }

    @Test
    @DisplayName("TC_SE_07: Vao /products khi chua dang nhap -> bi chuyen ve /login")
    void productsRequiresLogin() {
        new ProductPage(driver).open();

        assertTrue(driver.getCurrentUrl().endsWith("/login"));
        assertTrue(new LoginPage(driver).isDisplayed());
    }

    @Test
    @DisplayName("TC_SE_08: Dang xuat -> quay ve /login, khong vao lai duoc /products")
    void logout() {
        new LoginPage(driver).loginAs("sinhvien", "Sv@12345").logout();
        assertTrue(driver.getCurrentUrl().endsWith("/login"));

        new ProductPage(driver).open();
        assertTrue(driver.getCurrentUrl().endsWith("/login"));
    }
}
