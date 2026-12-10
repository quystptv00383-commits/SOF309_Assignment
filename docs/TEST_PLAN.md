# TEST PLAN — Mini Shop (SOF309)

| Mục | Nội dung |
| :--- | :--- |
| Đối tượng | Ứng dụng Mini Shop (Servlet–JSP, Embedded Tomcat 10.1, dữ liệu CSV) |
| Cơ sở | `BUSINESS_RULES.md` (BR-AUTH-01/02, BR-PROD-01/02/03, BR-DISC-01/02/03) |
| Phạm vi | Đăng nhập, Đăng ký, Đăng xuất, CRUD + Tìm kiếm sản phẩm, Tính tiền & giảm giá |
| Ngoài phạm vi | Hiệu năng, bảo mật nâng cao (SQLi/XSS), đa trình duyệt (chỉ Chrome) |
| Nguyên tắc | Chỉ viết test + tài liệu, **không sửa code DEV** (`src/main/`); ghi kết quả trung thực |

## 1. Chiến lược theo tầng

| Tầng | Công cụ | Kỹ thuật | Tiêu chí số lượng | Đạt |
| :--- | :--- | :--- | :--- | :--- |
| Service | JUnit 5 (+ `@ParameterizedTest`, `@BeforeEach reset()`) | Phân vùng tương đương, giá trị biên, negative | ≥ 12 TC | 38 TC |
| Servlet | TestNG + Mockito (mock request/response/session/dispatcher) | Kiểm tra redirect/forward/attribute, group `smoke`/`regression` | ≥ 8 TC, ≥ 3 smoke | 15 TC, 5 smoke |
| UI (JSP) | Selenium WebDriver 4 + POM | E2E: Register ≥2, Login ≥2, CRUD/Search ≥4 | ≥ 8 TC | 13 TC (3 / 5 / 5) |

## 2. Phân vùng & giá trị biên chính

| Quy tắc | Phân vùng hợp lệ | Biên kiểm thử | Không hợp lệ |
| :--- | :--- | :--- | :--- |
| Bulk discount (qty) | 1–4: 0%, 5–9: 5%, ≥10: 10% | 4, 5, 9, 10 | 0 (exception) |
| Coupon (afterBulk) | ≥ 500.000 | 499.999, 500.000, 475.000 (subtotal = 500.000) | Mã lạ → exception |
| SALE10 trần | 10% ≤ 100.000 | afterBulk 2.000.000 | — |
| Username | 4–20 ký tự `[A-Za-z0-9_]` | 3, 4, 20, 21 | Ký tự `-`, trùng (khác hoa/thường) |
| Password | 6–20, ≥1 hoa, ≥1 số | 5, 6, 20, 21 | Thiếu hoa / thiếu số / confirm sai |
| Tên SP | 3–100 ký tự | 2, 3, 100 | rỗng |
| Giá SP | 0 < price ≤ 1 tỷ | 0, 1, 1 tỷ, 1 tỷ + 1 | — |
| Số lượng SP | 0–10.000 | -1, 0, 10.000, 10.001 | — |

## 3. Môi trường

| Thành phần | Phiên bản |
| :--- | :--- |
| JDK | 17+ (đã chạy thật với JDK 21; CI dùng Temurin 17) |
| Maven | 3.9 (bản đi kèm IntelliJ) |
| Trình duyệt | Google Chrome (headless mặc định, `-Dheadless=false` để xem) |
| CI | GitHub Actions `ubuntu-latest` (`.github/workflows/tests.yml`) |

## 4. Tiêu chí vào / ra

* **Vào:** project build được (`mvn compile`), dữ liệu CSV mẫu đầy đủ.
* **Ra:** chạy đủ 3 bộ test, có report (Surefire, TestNG HTML, Extent + screenshot), mọi Fail đều có Bug Report trong `testcase.md` mục 5.

## 5. Rủi ro

| Rủi ro | Biện pháp |
| :--- | :--- |
| Dữ liệu dùng chung (singleton `DataStore`) làm test phụ thuộc nhau | JUnit/TestNG gọi `DataStore.getInstance().reset()` trước mỗi test; Selenium dùng mã/username duy nhất |
| Selenium assert khi trang chưa tải xong | `BasePage.clickAndWaitReload()` chờ trang cũ "stale" |
| Popup Password Manager của Chrome chiếm focus, mất ký tự gõ | Tắt Password Manager trong `ChromeOptions` |
| Profile `testng` của pom gốc bị surefire chạy bằng JUnit Platform (bỏ qua `testng.xml`) | Khai báo provider `surefire-testng` trong profile `testng` |
