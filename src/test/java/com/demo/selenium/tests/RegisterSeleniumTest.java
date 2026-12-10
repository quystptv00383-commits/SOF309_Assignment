package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01: Dang ky hop le -> chuyen sang /login?registered=true, hien thong bao thanh cong")
    void registerSuccess() {
        String u = "se_user" + uniq();
        new RegisterPage(driver).open().register(u, u + "@fpt.edu.vn", "Test@123", "Test@123");

        LoginPage login = new LoginPage(driver);
        assertTrue(login.currentUrl().contains("/login?registered=true"));
        assertEquals("Dang ky thanh cong! Vui long dang nhap.", login.successMessage());
    }

    @Test
    @DisplayName("TC_SE_02: Xac nhan mat khau khong khop -> bao loi tren form")
    void registerConfirmMismatch() {
        RegisterPage page = new RegisterPage(driver).open();
        page.register("se_mismatch", "mismatch@fpt.edu.vn", "Test@123", "Test@999");

        assertEquals("Xac nhan mat khau khong khop", page.errorMessage());
    }

    @Test
    @DisplayName("TC_SE_03: Username da ton tai (admin) -> bao loi")
    void registerDuplicateUsername() {
        RegisterPage page = new RegisterPage(driver).open();
        page.register("admin", "admin2@fpt.edu.vn", "Test@123", "Test@123");

        assertEquals("Username da ton tai", page.errorMessage());
    }
}
