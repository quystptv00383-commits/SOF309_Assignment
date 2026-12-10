# MINH CHỨNG SỬ DỤNG AI (Y6)

* **Công cụ AI:** Claude Code (model Claude Opus 5.5) trong Claude Desktop, có quyền đọc repo và chạy Maven.
* **Ngày thực hiện:** 2026-12-10.
* **Cách dùng RAG:** nạp nguyên văn `BUSINESS_RULES.md` + `README.md` + mã nguồn `src/main/` làm ngữ cảnh; test case chỉ được suy ra từ các quy tắc BR-xxx, mã nguồn chỉ dùng để lấy tên class/method/id phần tử.

> **Lưu ý trung thực:** file này ghi lại đúng những gì đã diễn ra trong phiên làm việc với AI. Các mục có ghi **"(SV bổ sung)"** là phần sinh viên phải tự làm/tự ghi khi tự chỉnh sửa, kèm ảnh chụp phiên chat của mình.

---

## 1. Thiết kế Test Case & Test Plan (Gen AI + RAG)

**Prompt (yêu cầu gốc + ngữ cảnh):**
```text
Đề mẫu https://github.com/tqbinh1268/SOF309ProjectTestDemo.git đọc và làm bài cho tôi ...
[AI tự nạp ngữ cảnh: README.md, BUSINESS_RULES.md, testcase.md, Assignment.pdf, toàn bộ src/main/]
```

**Phiên bản AI sinh:** `testcase.md` (66 TC) và `docs/TEST_PLAN.md` trong commit đầu tiên của bài làm.

**Cách AI áp dụng RAG để phát hiện lỗi:** đối chiếu từng quy tắc với code →
* BR-DISC-03 nói điều kiện coupon tính trên `afterBulk`, code dùng `subtotal` → thiết kế TC_JU_10/11 ở đúng điểm hai cách tính cho kết quả khác nhau (`100000 × 5`: subtotal = 500.000, afterBulk = 475.000).
* BR-PROD-01 yêu cầu đăng nhập cho cả `GET` và `POST` → TC_TN_14.
* Form `products.jsp` gửi `productId`, servlet đọc `id` → TC_TN_15, TC_SE_12.

**Điều chỉnh thực tế sau khi chạy test:**

| TC | Trước | Sau | Lý do |
| :--- | :--- | :--- | :--- |
| Các TC Selenium CRUD | Thiết kế ban đầu dùng mã `SE<số>` sinh ngẫu nhiên | Giữ nguyên, mỗi test tự tạo dữ liệu | Server dùng chung trong cả lượt chạy, tránh phụ thuộc thứ tự |
| Kết quả Pass/Fail | Trống | Điền theo kết quả chạy thật | Yêu cầu ghi trung thực |

**Bản chỉnh sửa của sinh viên (SV bổ sung):** ghi lại những TC em tự thêm/sửa/xóa so với bản AI và lý do.

---

## 2. Viết Page Object & Test Script

**Yêu cầu cho AI:** viết Selenium 4 (Java, JUnit 5) theo POM — `selenium/pages` (BasePage, LoginPage, RegisterPage, ProductPage) và `selenium/tests` (*SeleniumTest), có screenshot + Extent Report cho mỗi test, dựa trên id phần tử trong các file JSP.

**Code AI viết lần đầu (thật, trích `RegisterPage`):**
```java
driver.findElement(By.id("btn-register")).click();
```

**Code cuối (sau khi chạy thấy TC_SE_01 fail giả):**
```java
// BasePage
protected void clickAndWaitReload(WebElement el) {
    WebElement oldPage = driver.findElement(By.tagName("html"));
    el.click();
    wait.until(ExpectedConditions.stalenessOf(oldPage));
}
// RegisterPage
clickAndWaitReload(By.id("btn-register"));
```
Lý do: bản đầu assert ngay sau `click()` nên URL đôi khi vẫn là `/register`. Bản cuối chờ trang cũ bị thay thế rồi mới assert. Áp dụng cho mọi nút submit/link trong `LoginPage`, `RegisterPage`, `ProductPage`.

---

## 3. Xử lý lỗi & Debug (log lỗi + cách AI hỗ trợ)

| # | Log lỗi (trích) | AI phân tích | Cách xử lý |
| :--- | :--- | :--- | :--- |
| 1 | `mvn test -Ptestng` lại chạy `com.demo.junit.*Test` (59 test JUnit), không chạy `testng.xml` | Classpath có cả `junit-jupiter` và `testng` → surefire 3.5 tự chọn **JUnit Platform provider**, bỏ qua `suiteXmlFiles` | Thêm dependency `org.apache.maven.surefire:surefire-testng:3.5.2` cho surefire trong profile `testng` (chỉ sửa cấu hình test) |
| 2 | `TimeoutException: waiting for visibility of element located by By.id: welcome-user` ở TC_SE_04, chỉ khi chạy sau TC_SE_08 (đăng xuất) | Viết test debug tạm in giá trị ô input → `username/password` rỗng sau `sendKeys`. Nguyên nhân: popup "lưu/đổi mật khẩu" của Chrome Password Manager chiếm focus bàn phím | Tắt Password Manager trong `ChromeOptions` (`credentials_enable_service=false`, `profile.password_manager_enabled=false`, `profile.password_manager_leak_detection=false`); xóa test debug tạm |
| 3 | `RegisterSeleniumTest.registerSuccess:19 expected: <true> but was: <false>` | Assert trước khi trang chuyển hướng xong (race condition); screenshot cho thấy form vẫn còn dữ liệu | `clickAndWaitReload()` (mục 2) |
| 4 | `IOException: Unable to establish loopback connection` khi tạo `ChromeDriver` | Lỗi môi trường của máy chạy AI (Unix-domain socket của JDK trong tiến trình surefire), không phải lỗi code | Chạy với `-DargLine=-Djdk.net.unixdomain.tmpdir=D:/tmp_uds` trên máy đó; không đưa vào pom |

---

## 4. Viết GitHub Actions

**Yêu cầu cho AI:** workflow chạy khi push/pull request vào `main`, hỗ trợ chạy riêng group smoke, chạy JUnit, TestNG, Selenium headless, upload report + screenshot lên Artifacts kể cả khi test fail.

**File:** [`.github/workflows/tests.yml`](../.github/workflows/tests.yml)

| Phần | Giải thích |
| :--- | :--- |
| `on: push / pull_request / workflow_dispatch` | Tự chạy khi push/PR vào `main`; chạy tay được (tab Actions → Run workflow), có tùy chọn `smoke_only` |
| `actions/setup-java@v4` + `cache: maven` | Cài JDK 17 Temurin, cache thư viện Maven |
| Job `testng-smoke` | `mvn test -Ptestng -Dgroups=smoke` — chạy nhanh các TC quan trọng |
| Job `testng` (`needs: testng-smoke`) | Chạy bộ đầy đủ sau khi smoke chạy xong |
| Job `selenium` | Runner Ubuntu có sẵn Chrome; Selenium Manager tự tải chromedriver; test tự bật AppServer |
| `if: always()` + `upload-artifact@v4` | Luôn upload report, kể cả khi test fail |

Vì code DEV có 3 bug thật (BUG-01..03), các job `junit`, `testng`, `selenium` sẽ báo **đỏ** — đúng với kết quả kiểm thử; job `testng-smoke` **xanh**.

---

## 5. Tối ưu & Review

| Đề xuất | Đã áp dụng? | Lý do |
| :--- | :--- | :--- |
| Gom các case biên bằng `@ParameterizedTest` + `@CsvSource` | Có | Giảm code lặp, dễ thêm biên |
| Lớp cha `ServletTestBase` tạo mock + `DataStore.reset()` chung | Có | Mỗi test TestNG ngắn, độc lập dữ liệu |
| 1 ChromeDriver cho mỗi class, xóa cookie ở `@BeforeEach` | Có | Nhanh hơn tạo trình duyệt cho từng test, vẫn tách phiên |
| `@TestMethodOrder` cố định thứ tự Selenium | Không | Test đã độc lập (tự tạo dữ liệu riêng) |
| Sửa 3 bug trong `src/main/` cho test xanh | Không | Đề cấm sửa code DEV; chỉ ghi Bug Report + gợi ý sửa |
| `Thread.sleep` để chờ trang | Không | Dễ chập chờn; dùng `WebDriverWait` + `stalenessOf` |
| `-Dmaven.test.failure.ignore` cho CI xanh | Không | Che mất bug; giữ đỏ để phản ánh đúng kết quả |

**Quyết định của sinh viên (SV bổ sung):** xác nhận đồng ý/không đồng ý từng đề xuất và ghi ý kiến riêng.
