package com.demo.junit;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test ProductService theo BR-PROD-02 (rang buoc du lieu) va BR-PROD-03 (tim kiem, xoa).
 */
class ProductServiceTest {
    private ProductService service;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        service = new ProductService();
    }

    @Test
    @DisplayName("TC_JU_28: Them san pham hop le -> ma tu dong viet hoa")
    void createValid() {
        Product p = service.create("sp100", "Loa Bluetooth", 500000, 10, "Am thanh");
        assertEquals("SP100", p.getCode());
        assertEquals(5, p.getId());
        assertEquals(5, service.findAll().size());
    }

    @Test
    @DisplayName("TC_JU_29: Them san pham trung ma (sp001) -> loi")
    void createDuplicateCode() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create("sp001", "Ban phim moi", 100000, 1, "Phu kien"));
    }

    @ParameterizedTest(name = "TC_JU_30 | gia tri bien hop le: name={0}, price={1}, qty={2}")
    @DisplayName("TC_JU_30: Gia tri bien hop le (name 3/100 ky tu, price 1 / 1 ty, qty 0 / 10000)")
    @CsvSource({
            "abc, 1, 0",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, 1000000000, 10000"
    })
    void createBoundaryValid(String name, double price, int qty) {
        assertNotNull(service.create("BV" + qty, name, price, qty, "Test"));
    }

    @ParameterizedTest(name = "TC_JU_31 | khong hop le: name={0}, price={1}, qty={2}")
    @DisplayName("TC_JU_31: Gia tri bien khong hop le (name 2 ky tu, price 0 / >1 ty, qty -1 / 10001)")
    @CsvSource({
            "ab, 1000, 1",
            "Ten hop le, 0, 1",
            "Ten hop le, 1000000001, 1",
            "Ten hop le, 1000, -1",
            "Ten hop le, 1000, 10001"
    })
    void createBoundaryInvalid(String name, double price, int qty) {
        assertThrows(IllegalArgumentException.class,
                () -> service.create("SPX", name, price, qty, "Test"));
    }

    @ParameterizedTest(name = "TC_JU_32 | code/category rong: [{0}]")
    @DisplayName("TC_JU_32: Ma san pham / danh muc rong -> loi")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void createBlankCodeOrCategory(String blank) {
        assertThrows(IllegalArgumentException.class, () -> service.create(blank, "Ten hop le", 1000, 1, "Test"));
        assertThrows(IllegalArgumentException.class, () -> service.create("SPY", "Ten hop le", 1000, 1, blank));
    }

    @Test
    @DisplayName("TC_JU_33: Cap nhat giu nguyen ma cua chinh minh -> thanh cong")
    void updateKeepOwnCode() {
        Product p = service.update(1, "SP001", "Ban phim co K2 V2", 1900000, 20, "Phu kien");
        assertEquals("Ban phim co K2 V2", p.getName());
        assertEquals(20, service.findById(1).orElseThrow().getQuantity());
    }

    @Test
    @DisplayName("TC_JU_34: Cap nhat sang ma cua san pham khac -> loi")
    void updateToOtherCode() {
        assertThrows(IllegalArgumentException.class,
                () -> service.update(1, "SP002", "Ban phim co", 1900000, 20, "Phu kien"));
    }

    @Test
    @DisplayName("TC_JU_35: Cap nhat ID khong ton tai -> loi")
    void updateNotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> service.update(999, "SP999", "Khong ton tai", 1000, 1, "Test"));
    }

    @Test
    @DisplayName("TC_JU_36: Xoa ID ton tai -> true, ID khong ton tai -> false")
    void delete() {
        assertTrue(service.delete(1));
        assertFalse(service.findById(1).isPresent());
        assertFalse(service.delete(999));
    }

    @ParameterizedTest(name = "TC_JU_37 | keyword={0} -> {1} ket qua")
    @DisplayName("TC_JU_37: Tim kiem theo ma/ten/danh muc, khong phan biet hoa thuong")
    @CsvSource({
            "sp003, 1",
            "LOGITECH, 1",
            "phu kien, 2",
            "khongco, 0"
    })
    void search(String keyword, int expectedSize) {
        assertEquals(expectedSize, service.search(keyword).size());
    }

    @ParameterizedTest(name = "TC_JU_38 | keyword rong [{0}] -> tra ve toan bo")
    @DisplayName("TC_JU_38: Keyword rong/null -> tra ve toan bo danh sach")
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void searchBlankReturnsAll(String keyword) {
        List<Product> all = service.search(keyword);
        assertEquals(4, all.size());
    }
}
