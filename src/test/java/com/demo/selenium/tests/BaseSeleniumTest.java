package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.demo.AppServer;
import com.demo.selenium.pages.BasePage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.IOException;
import java.net.Socket;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;

/**
 * Khung chung cho Selenium:
 * - Tu khoi dong AppServer (Embedded Tomcat) neu cong 8080 chua co ai chay.
 * - Moi class dung 1 ChromeDriver (headless mac dinh; -Dheadless=false de xem trinh duyet).
 * - Chup screenshot sau MOI test va ghi Extent Report: target/extent-reports/selenium-report.html
 */
public abstract class BaseSeleniumTest {
    private static final Path SCREENSHOT_DIR = Path.of("target", "screenshots");
    private static final ExtentReports EXTENT = new ExtentReports();

    static {
        ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/selenium-report.html");
        spark.config().setReportName("Mini Shop - Selenium E2E Report");
        EXTENT.attachReporter(spark);
    }

    protected static WebDriver driver;

    @BeforeAll
    static void startServerAndBrowser() throws Exception {
        ensureServerRunning();
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1366,900", "--no-sandbox", "--disable-dev-shm-usage",
                "--disable-features=PasswordLeakDetection");
        // Tat Password Manager: popup "luu/doi mat khau" cua Chrome chiem focus, lam sendKeys bi mat chu
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        driver = new ChromeDriver(options);
    }

    @BeforeEach
    void freshSession() {
        driver.get(BasePage.BASE_URL + "/login");
        driver.manage().deleteAllCookies(); // moi test bat dau o trang thai chua dang nhap
    }

    @AfterAll
    static void quitBrowser() {
        if (driver != null) {
            driver.quit();
        }
        EXTENT.flush();
    }

    @RegisterExtension
    final TestWatcher reporter = new TestWatcher() {
        @Override
        public void testSuccessful(ExtensionContext ctx) {
            record(ctx, null);
        }

        @Override
        public void testFailed(ExtensionContext ctx, Throwable cause) {
            record(ctx, cause);
        }
    };

    private void record(ExtensionContext ctx, Throwable cause) {
        ExtentTest test = EXTENT.createTest(ctx.getDisplayName())
                .assignCategory(ctx.getRequiredTestClass().getSimpleName());
        test.info("URL cuoi: " + driver.getCurrentUrl());
        String shot = screenshot(ctx.getRequiredTestMethod().getName());
        if (cause == null) {
            test.pass("PASS", MediaEntityBuilder.createScreenCaptureFromPath(shot).build());
        } else {
            test.fail(cause, MediaEntityBuilder.createScreenCaptureFromPath(shot).build());
        }
    }

    /** Luu screenshot vao target/screenshots, tra ve duong dan tuong doi tu file report. */
    private String screenshot(String name) {
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            Path src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            Path dest = SCREENSHOT_DIR.resolve(getClass().getSimpleName() + "_" + name + ".png");
            Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
            return "../screenshots/" + dest.getFileName();
        } catch (IOException e) {
            throw new IllegalStateException("Khong chup duoc screenshot", e);
        }
    }

    private static void ensureServerRunning() throws Exception {
        URI uri = URI.create(BasePage.BASE_URL);
        if (isPortOpen(uri.getHost(), uri.getPort())) {
            return; // da co AppServer chay san (vd: chay tay trong IntelliJ)
        }
        Thread server = new Thread(() -> {
            try {
                AppServer.main(new String[0]);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }, "embedded-tomcat");
        server.setDaemon(true);
        server.start();
        for (int i = 0; i < 120 && !isPortOpen(uri.getHost(), uri.getPort()); i++) {
            Thread.sleep(500);
        }
        if (!isPortOpen(uri.getHost(), uri.getPort())) {
            throw new IllegalStateException("AppServer khong khoi dong duoc tai " + uri);
        }
    }

    private static boolean isPortOpen(String host, int port) {
        try (Socket ignored = new Socket(host, port)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /** Hau to duy nhat de du lieu test khong trung nhau giua cac lan chay. */
    protected static String uniq() {
        return String.valueOf(System.nanoTime() % 1_000_000);
    }
}
