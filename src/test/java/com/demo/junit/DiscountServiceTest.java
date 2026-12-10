package com.demo.junit;

import com.demo.service.DiscountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test DiscountService theo BR-DISC-01..03 (phan vung tuong duong + gia tri bien).
 */
class DiscountServiceTest {
    private DiscountService service;

    @BeforeEach
    void setUp() {
        service = new DiscountService();
    }

    @ParameterizedTest(name = "TC_JU_01..04 | price={0}, qty={1} -> {2}")
    @DisplayName("TC_JU_01-04: Giam gia theo so luong tai cac gia tri bien 4/5/9/10")
    @CsvSource({
            "100000, 4, 400000",   // 1-4: 0%
            "100000, 5, 475000",   // 5-9: 5%
            "100000, 9, 855000",   // 5-9: 5%
            "100000, 10, 900000"   // >=10: 10%
    })
    void bulkDiscountBoundaries(double price, int qty, double expected) {
        assertEquals(expected, service.calculateFinalPrice(price, qty, ""), 0.001);
    }

    @Test
    @DisplayName("TC_JU_05: Coupon null -> khong giam them")
    void nullCouponNoExtraDiscount() {
        assertEquals(100000, service.calculateFinalPrice(100000, 1, null), 0.001);
    }

    @ParameterizedTest(name = "TC_JU_06..09 | price={0}, qty={1}, coupon={2} -> {3}")
    @DisplayName("TC_JU_06-09: Ap ma SALE10 / VIP50K (afterBulk >= 500.000)")
    @CsvSource({
            "600000, 1, SALE10, 540000",    // giam 10% = 60.000
            "2000000, 1, SALE10, 1900000",  // 10% = 200.000 nhung toi da 100.000
            "500000, 1, VIP50K, 450000",    // bien dung 500.000
            "499999, 1, VIP50K, 499999"     // duoi bien -> khong giam
    })
    void couponOnAfterBulk(double price, int qty, String coupon, double expected) {
        assertEquals(expected, service.calculateFinalPrice(price, qty, coupon), 0.001);
    }

    @ParameterizedTest(name = "TC_JU_10..11 | coupon={0}")
    @DisplayName("TC_JU_10-11: subtotal=500.000 nhung afterBulk=475.000 < 500.000 -> KHONG duoc ap coupon")
    @CsvSource({"SALE10", "VIP50K"})
    void couponMustUseAfterBulkNotSubtotal(String coupon) {
        // BR-DISC-03: dieu kien coupon tinh tren afterBulk (475.000) -> khong giam them
        assertEquals(475000, service.calculateFinalPrice(100000, 5, coupon), 0.001);
    }

    @Test
    @DisplayName("TC_JU_12: Don gia = 0 -> IllegalArgumentException")
    void zeroPriceThrows() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateFinalPrice(0, 1, ""));
    }

    @Test
    @DisplayName("TC_JU_13: So luong = 0 -> IllegalArgumentException")
    void zeroQuantityThrows() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateFinalPrice(100000, 0, ""));
    }

    @Test
    @DisplayName("TC_JU_14: Ma giam gia khong hop le -> IllegalArgumentException")
    void invalidCouponThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.calculateFinalPrice(100000, 1, "ABC"));
        assertTrue(ex.getMessage().startsWith("Ma giam gia khong hop le"));
    }
}
