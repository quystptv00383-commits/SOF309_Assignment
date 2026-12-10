package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test AuthService theo BR-AUTH-01 (login) va BR-AUTH-02 (register).
 */
class AuthServiceTest {
    private AuthService service;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        service = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_15: Dang nhap hop le admin/Admin@123")
    void loginValid() {
        User user = service.login("admin", "Admin@123");
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
    }

    @Test
    @DisplayName("TC_JU_16: Mat khau phan biet hoa/thuong (admin@123) -> loi")
    void loginPasswordCaseSensitive() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.login("admin", "admin@123"));
        assertEquals("Mat khau khong chinh xac", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_17: Tai khoan bi khoa -> IllegalStateException")
    void loginLockedUser() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.login("lockeduser", "Lock@123"));
        assertEquals("Tai khoan da bi khoa", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_18: Tai khoan khong ton tai -> loi")
    void loginUnknownUser() {
        assertThrows(IllegalArgumentException.class, () -> service.login("ghost", "Ghost@123"));
    }

    @ParameterizedTest(name = "TC_JU_19 | username=[{0}] password=[{1}]")
    @DisplayName("TC_JU_19: Username/Password rong -> loi")
    @CsvSource(value = {"'', Admin@123", "admin, ''", "'   ', Admin@123", "NULL, NULL"}, nullValues = "NULL")
    void loginBlankInput(String username, String password) {
        assertThrows(IllegalArgumentException.class, () -> service.login(username, password));
    }

    @Test
    @DisplayName("TC_JU_20: Dang ky hop le -> role USER, active = true")
    void registerValid() {
        User user = service.register("newuser_01", "new01@fpt.edu.vn", "Abc123", "Abc123");
        assertTrue(user.getId() > 0);
        assertEquals("USER", user.getRole());
        assertTrue(user.isActive());
    }

    @ParameterizedTest(name = "TC_JU_21 | username hop le tai bien: {0}")
    @DisplayName("TC_JU_21: Username 4 va 20 ky tu (bien hop le)")
    @ValueSource(strings = {"abcd", "abcdefghij_123456789"})
    void registerUsernameBoundaryValid(String username) {
        assertNotNull(service.register(username, username + "@mail.com", "Abc123", "Abc123"));
    }

    @ParameterizedTest(name = "TC_JU_22 | username khong hop le: [{0}]")
    @DisplayName("TC_JU_22: Username 3 ky tu / 21 ky tu / ky tu dac biet -> loi")
    @ValueSource(strings = {"abc", "abcdefghij_1234567890", "user-name"})
    void registerUsernameInvalid(String username) {
        assertThrows(IllegalArgumentException.class,
                () -> service.register(username, "x@mail.com", "Abc123", "Abc123"));
    }

    @Test
    @DisplayName("TC_JU_23: Email sai dinh dang -> loi")
    void registerInvalidEmail() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.register("user1234", "user.mail.com", "Abc123", "Abc123"));
        assertEquals("Email khong dung dinh dang", ex.getMessage());
    }

    @ParameterizedTest(name = "TC_JU_24 | password khong hop le: [{0}]")
    @DisplayName("TC_JU_24: Password 5 ky tu / thieu chu hoa / thieu so / 21 ky tu -> loi")
    @ValueSource(strings = {"Abc12", "abc123", "Abcdef", "Abcdefghij1234567890x"})
    void registerInvalidPassword(String password) {
        assertThrows(IllegalArgumentException.class,
                () -> service.register("user1234", "u1234@mail.com", password, password));
    }

    @Test
    @DisplayName("TC_JU_25: Confirm password khong khop -> loi")
    void registerConfirmMismatch() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.register("user1234", "u1234@mail.com", "Abc123", "Abc124"));
        assertEquals("Xac nhan mat khau khong khop", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_26: Username trung (khong phan biet hoa/thuong: ADMIN) -> loi")
    void registerDuplicateUsername() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.register("ADMIN", "other@mail.com", "Abc123", "Abc123"));
        assertEquals("Username da ton tai", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_27: Email trung -> loi")
    void registerDuplicateEmail() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.register("user1234", "admin@minishop.vn", "Abc123", "Abc123"));
        assertEquals("Email da duoc su dung", ex.getMessage());
    }
}
