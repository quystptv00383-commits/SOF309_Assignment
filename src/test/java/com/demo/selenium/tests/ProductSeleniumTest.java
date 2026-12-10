package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductSeleniumTest extends BaseSeleniumTest {
    private ProductPage page;

    @BeforeEach
    void login() {
        page = new LoginPage(driver).loginAs("admin", "Admin@123");
    }

    /** Tao 1 san pham rieng cho test, tra ve ma san pham. */
    private String createProduct(String name) {
        String code = "SE" + uniq();
        page.fillAndSave(code, name, "150000", "10", "Selenium");
        return code;
    }

    @Test
    @DisplayName("TC_SE_09: Them san pham hop le -> thong bao thanh cong, xuat hien trong bang")
    void createProduct() {
        String code = createProduct("San pham Selenium");

        assertEquals("Them san pham thanh cong!", page.successMessage());
        assertTrue(page.hasProduct(code));
    }

    @Test
    @DisplayName("TC_SE_10: Them san pham ten 2 ky tu -> bao loi, khong them")
    void createProductInvalidName() {
        String code = "SE" + uniq();
        page.fillAndSave(code, "ab", "150000", "10", "Selenium");

        assertEquals("Ten san pham phai tu 3-100 ky tu", page.errorMessage());
        assertFalse(page.hasProduct(code));
    }

    @Test
    @DisplayName("TC_SE_11: Tim kiem 'logitech' -> chi hien SP002")
    void searchProduct() {
        page.search("logitech");

        assertEquals(1, page.rowCount());
        assertEquals("SP002", page.allCodes().get(0));
    }

    @Test
    @DisplayName("TC_SE_12: Sua ten san pham -> thong bao cap nhat thanh cong, ten moi hien trong bang")
    void editProduct() {
        String code = createProduct("Ten truoc khi sua");
        page.clickEdit(code);
        page.fillAndSave(code, "Ten sau khi sua", "200000", "5", "Selenium");

        assertEquals("Cap nhat san pham thanh cong!", page.successMessage());
        assertEquals("Ten sau khi sua", page.productName(code));
    }

    @Test
    @DisplayName("TC_SE_13: Xoa san pham -> thong bao thanh cong, bien mat khoi bang")
    void deleteProduct() {
        String code = createProduct("San pham se bi xoa");
        page.clickDelete(code);

        assertEquals("Xoa san pham thanh cong!", page.successMessage());
        assertFalse(page.hasProduct(code));
    }
}
