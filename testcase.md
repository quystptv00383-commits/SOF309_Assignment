# TÀI LIỆU TEST CASE (`testcase.md`)

> Thiết kế bằng **Gen AI + RAG** (ngữ cảnh: `BUSINESS_RULES.md`), áp dụng **phân vùng tương đương**, **giá trị biên**, **negative test**.
> Kết quả `Pass/Fail` là kết quả **chạy thực tế** ngày 2026-12-10 (JDK 21, Maven 3.9, Chrome headless). Không sửa code DEV trong `src/main/`.
> Chi tiết bug xem mục 5. Test Plan: [`docs/TEST_PLAN.md`](docs/TEST_PLAN.md). Minh chứng AI: [`docs/AI_EVIDENCE.md`](docs/AI_EVIDENCE.md).

## Tổng hợp

| Phần | Số TC (ID) | Số lượt chạy | Pass | Fail | Class test |
| :--- | :---: | :---: | :---: | :---: | :--- |
| JUnit 5 | 38 | 59 (có `@ParameterizedTest`) | 36 TC | 2 TC (TC_JU_10, 11) | `DiscountServiceTest`, `AuthServiceTest`, `ProductServiceTest` |
| TestNG | 15 (5 `smoke`) | 15 | 13 | 2 (TC_TN_14, 15) | `LoginServletTestNG`, `RegisterServletTestNG`, `ProductServletTestNG` |
| Selenium | 13 | 13 | 12 | 1 (TC_SE_12) | `RegisterSeleniumTest`, `LoginSeleniumTest`, `ProductSeleniumTest` |
| **Tổng** | **66** | **87** | **61** | **5** | |

Mọi TC `Fail` đều do **lỗi của code DEV** (ghi nhận trung thực), không phải lỗi test.

---

## 1. Phần JUnit 5 — Unit Test (Tầng `Service`)
*Phạm vi: `AuthService`, `ProductService`, `DiscountService`. Lệnh: `mvn test -Pjunit`.*

| Mã TC | Tên Test Case | Class / Method đích | Input | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Không giảm khi qty = 4 (biên trên nhóm 1–4) | `DiscountService.calculateFinalPrice` | `price=100000, qty=4, coupon=""` | `400000` | Pass |
| TC_JU_02 | Giảm 5% khi qty = 5 (biên dưới nhóm 5–9) | `DiscountService.calculateFinalPrice` | `100000, 5, ""` | `475000` | Pass |
| TC_JU_03 | Giảm 5% khi qty = 9 (biên trên nhóm 5–9) | `DiscountService.calculateFinalPrice` | `100000, 9, ""` | `855000` | Pass |
| TC_JU_04 | Giảm 10% khi qty = 10 (biên dưới nhóm ≥10) | `DiscountService.calculateFinalPrice` | `100000, 10, ""` | `900000` | Pass |
| TC_JU_05 | Coupon `null` → không giảm thêm | `DiscountService.calculateFinalPrice` | `100000, 1, null` | `100000` | Pass |
| TC_JU_06 | SALE10 giảm 10% khi afterBulk ≥ 500.000 | `DiscountService.calculateFinalPrice` | `600000, 1, SALE10` | `540000` | Pass |
| TC_JU_07 | SALE10 giảm tối đa 100.000 | `DiscountService.calculateFinalPrice` | `2000000, 1, SALE10` | `1900000` | Pass |
| TC_JU_08 | VIP50K tại biên afterBulk = 500.000 | `DiscountService.calculateFinalPrice` | `500000, 1, VIP50K` | `450000` | Pass |
| TC_JU_09 | VIP50K dưới biên (499.999) → không giảm | `DiscountService.calculateFinalPrice` | `499999, 1, VIP50K` | `499999` | Pass |
| TC_JU_10 | SALE10: subtotal 500.000 nhưng afterBulk 475.000 → không giảm | `DiscountService.calculateFinalPrice` | `100000, 5, SALE10` | `475000` (thực tế `427500`) | **Fail – BUG-01** |
| TC_JU_11 | VIP50K: subtotal 500.000 nhưng afterBulk 475.000 → không giảm | `DiscountService.calculateFinalPrice` | `100000, 5, VIP50K` | `475000` (thực tế `425000`) | **Fail – BUG-01** |
| TC_JU_12 | Đơn giá = 0 | `DiscountService.calculateFinalPrice` | `0, 1, ""` | `IllegalArgumentException` | Pass |
| TC_JU_13 | Số lượng = 0 | `DiscountService.calculateFinalPrice` | `100000, 0, ""` | `IllegalArgumentException` | Pass |
| TC_JU_14 | Mã giảm giá không hợp lệ | `DiscountService.calculateFinalPrice` | `100000, 1, "ABC"` | `IllegalArgumentException("Ma giam gia khong hop le: ABC")` | Pass |
| TC_JU_15 | Đăng nhập hợp lệ | `AuthService.login` | `admin / Admin@123` | Trả về user `admin`, role `ADMIN` | Pass |
| TC_JU_16 | Mật khẩu phân biệt hoa/thường | `AuthService.login` | `admin / admin@123` | `"Mat khau khong chinh xac"` | Pass |
| TC_JU_17 | Tài khoản bị khóa | `AuthService.login` | `lockeduser / Lock@123` | `IllegalStateException("Tai khoan da bi khoa")` | Pass |
| TC_JU_18 | Tài khoản không tồn tại | `AuthService.login` | `ghost / Ghost@123` | `IllegalArgumentException` | Pass |
| TC_JU_19 | Username/password rỗng, khoảng trắng, null (4 bộ) | `AuthService.login` | `"" / Admin@123`, `admin / ""`, `"   "`, `null/null` | `IllegalArgumentException` | Pass |
| TC_JU_20 | Đăng ký hợp lệ | `AuthService.register` | `newuser_01, new01@fpt.edu.vn, Abc123, Abc123` | User mới, `role=USER`, `active=true` | Pass |
| TC_JU_21 | Username tại biên hợp lệ 4 và 20 ký tự | `AuthService.register` | `abcd`, `abcdefghij_123456789` | Đăng ký thành công | Pass |
| TC_JU_22 | Username 3 ký tự / 21 ký tự / có `-` | `AuthService.register` | `abc`, `abcdefghij_1234567890`, `user-name` | `IllegalArgumentException` | Pass |
| TC_JU_23 | Email sai định dạng | `AuthService.register` | `user.mail.com` | `"Email khong dung dinh dang"` | Pass |
| TC_JU_24 | Password 5 ký tự / thiếu hoa / thiếu số / 21 ký tự | `AuthService.register` | `Abc12`, `abc123`, `Abcdef`, `Abcdefghij1234567890x` | `IllegalArgumentException` | Pass |
| TC_JU_25 | Confirm password không khớp | `AuthService.register` | `Abc123 / Abc124` | `"Xac nhan mat khau khong khop"` | Pass |
| TC_JU_26 | Username trùng, khác hoa/thường | `AuthService.register` | `ADMIN` | `"Username da ton tai"` | Pass |
| TC_JU_27 | Email trùng | `AuthService.register` | `admin@minishop.vn` | `"Email da duoc su dung"` | Pass |
| TC_JU_28 | Thêm sản phẩm hợp lệ, mã tự viết hoa | `ProductService.create` | `sp100, Loa Bluetooth, 500000, 10, Am thanh` | Code `SP100`, id `5`, tổng 5 SP | Pass |
| TC_JU_29 | Thêm sản phẩm trùng mã (không phân biệt hoa/thường) | `ProductService.create` | `sp001, ...` | `IllegalArgumentException` | Pass |
| TC_JU_30 | Biên hợp lệ: name 3/100 ký tự, price 1 / 1 tỷ, qty 0 / 10000 | `ProductService.create` | 2 bộ dữ liệu biên | Thêm thành công | Pass |
| TC_JU_31 | Biên không hợp lệ: name 2 ký tự, price 0, price 1 tỷ + 1, qty -1, qty 10001 | `ProductService.create` | 5 bộ dữ liệu | `IllegalArgumentException` | Pass |
| TC_JU_32 | Mã SP / danh mục rỗng, null, khoảng trắng | `ProductService.create` | `null`, `""`, `"   "` | `IllegalArgumentException` | Pass |
| TC_JU_33 | Cập nhật giữ nguyên mã của chính mình | `ProductService.update` | `id=1, SP001, Ban phim co K2 V2, ...` | Cập nhật thành công | Pass |
| TC_JU_34 | Cập nhật sang mã của SP khác | `ProductService.update` | `id=1, code=SP002` | `IllegalArgumentException` | Pass |
| TC_JU_35 | Cập nhật ID không tồn tại | `ProductService.update` | `id=999` | `IllegalArgumentException` | Pass |
| TC_JU_36 | Xóa ID tồn tại / không tồn tại | `ProductService.delete` | `1`, `999` | `true`, `false` | Pass |
| TC_JU_37 | Tìm kiếm theo mã/tên/danh mục, không phân biệt hoa/thường | `ProductService.search` | `sp003`→1, `LOGITECH`→1, `phu kien`→2, `khongco`→0 | Đúng số kết quả | Pass |
| TC_JU_38 | Keyword rỗng/null/khoảng trắng → trả toàn bộ | `ProductService.search` | `null`, `""`, `"  "` | 4 sản phẩm | Pass |

---

## 2. Phần TestNG — Servlet Test & Group (Tầng `Servlet`)
*Mock `HttpServletRequest/Response/HttpSession/RequestDispatcher` bằng Mockito. Lệnh: `mvn test -Ptestng` · chỉ smoke: `mvn test -Ptestng -Dgroups=smoke`.*

| Mã TC | Tên Test Case | Class / Method đích | Group | Input | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_TN_01 | Login hợp lệ → lưu session, redirect `/products` | `LoginServlet.doPost` | `smoke`, `regression` | `admin / Admin@123` | `session.setAttribute("currentUser")`, `sendRedirect("/products")` | Pass |
| TC_TN_02 | Sai mật khẩu → forward `login.jsp` kèm lỗi | `LoginServlet.doPost` | `regression` | `admin / Sai@123` | `error="Mat khau khong chinh xac"`, forward, không redirect | Pass |
| TC_TN_03 | Tài khoản bị khóa | `LoginServlet.doPost` | `regression` | `lockeduser / Lock@123` | `error="Tai khoan da bi khoa"`, không tạo session | Pass |
| TC_TN_04 | GET `/login?registered=true` | `LoginServlet.doGet` | `regression` | `registered=true` | `success="Dang ky thanh cong! Vui long dang nhap."` | Pass |
| TC_TN_05 | Đăng ký hợp lệ | `RegisterServlet.doPost` | `smoke`, `regression` | `tester01, tester01@fpt.edu.vn, Test@123 x2` | `sendRedirect("/login?registered=true")`, user được tạo | Pass |
| TC_TN_06 | Confirm password không khớp | `RegisterServlet.doPost` | `regression` | `Test@123 / Test@999` | `error="Xac nhan mat khau khong khop"`, forward `register.jsp` | Pass |
| TC_TN_07 | Username đã tồn tại → giữ lại dữ liệu form | `RegisterServlet.doPost` | `regression` | `sinhvien, khac@fpt.edu.vn` | `error="Username da ton tai"`, set lại `username`, `email` | Pass |
| TC_TN_08 | GET `/products` chưa đăng nhập | `ProductServlet.doGet` | `smoke`, `regression` | session = null | `sendRedirect("/login")` | Pass |
| TC_TN_09 | GET `/products` đã đăng nhập | `ProductServlet.doGet` | `smoke`, `regression` | session có `currentUser` | `products` có 4 phần tử, forward `products.jsp` | Pass |
| TC_TN_10 | Xóa SP tồn tại | `ProductServlet.doGet` | `regression` | `action=delete, id=1` | `success="Xoa san pham thanh cong!"`, SP1 bị xóa | Pass |
| TC_TN_11 | Xóa SP không tồn tại | `ProductServlet.doGet` | `regression` | `action=delete, id=999` | `error="Khong tim thay san pham de xoa"` | Pass |
| TC_TN_12 | Thêm SP hợp lệ | `ProductServlet.doPost` | `smoke`, `regression` | `sp010, Webcam Logitech C920, 1500000, 12, Phu kien` | `success="Them san pham thanh cong!"`, có `SP010` | Pass |
| TC_TN_13 | Giá không phải số | `ProductServlet.doPost` | `regression` | `price=abc` | `error="Gia hoac so luong phai la so hop le"` | Pass |
| TC_TN_14 | POST `/products` khi chưa đăng nhập (BR-PROD-01) | `ProductServlet.doPost` | `regression` | session = null, form hợp lệ `SP012` | `sendRedirect("/login")`, không thêm SP | **Fail – BUG-02** |
| TC_TN_15 | Cập nhật SP với field `productId` (tên field thật của form JSP) | `ProductServlet.doPost` | `regression` | `productId=1, SP001, Ban phim Keychron K2 Pro` | `success="Cap nhat san pham thanh cong!"`, tên SP1 đổi | **Fail – BUG-03** |

Smoke: **5 TC** (TC_TN_01, 05, 08, 09, 12) — kết quả chạy riêng group smoke: **5/5 Pass**.

---

## 3. Phần Selenium — E2E UI Automation Test (Các trang `JSP`)
*Mô hình POM: `selenium/pages/*Page.java` + `selenium/tests/*SeleniumTest.java`. Test tự khởi động `AppServer` nếu cổng 8080 trống. Lệnh: `mvn test -Pselenium`.*

| Mã TC | Tên Test Case | Trang / Page Object | Các bước thực hiện | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký thành công | `RegisterPage`, `LoginPage` | Mở `/register`, nhập username mới, email, `Test@123` x2, bấm `#btn-register` | Sang `/login?registered=true`, `#success-msg` = "Dang ky thanh cong! Vui long dang nhap." | Pass |
| TC_SE_02 | Đăng ký – xác nhận mật khẩu sai | `RegisterPage` | Nhập `Test@123` / `Test@999`, bấm Đăng ký | `#error-msg` = "Xac nhan mat khau khong khop" | Pass |
| TC_SE_03 | Đăng ký – username trùng | `RegisterPage` | Nhập `admin`, bấm Đăng ký | `#error-msg` = "Username da ton tai" | Pass |
| TC_SE_04 | Đăng nhập thành công | `LoginPage`, `ProductPage` | Nhập `admin`, `Admin@123`, bấm `#btn-login` | Sang `/products`, `#welcome-user` = "Xin chao, admin" | Pass |
| TC_SE_05 | Đăng nhập sai mật khẩu | `LoginPage` | Nhập `admin`, `Sai@123` | `#error-msg` = "Mat khau khong chinh xac" | Pass |
| TC_SE_06 | Đăng nhập tài khoản bị khóa | `LoginPage` | Nhập `lockeduser`, `Lock@123` | `#error-msg` = "Tai khoan da bi khoa" | Pass |
| TC_SE_07 | Truy cập `/products` khi chưa đăng nhập | `ProductPage`, `LoginPage` | Xóa cookie, mở `/products` | Bị chuyển về `/login` | Pass |
| TC_SE_08 | Đăng xuất | `ProductPage`, `LoginPage` | Đăng nhập `sinhvien`, bấm `#btn-logout`, mở lại `/products` | Về `/login`, không vào lại được `/products` | Pass |
| TC_SE_09 | CRUD – Thêm sản phẩm | `ProductPage` | Đăng nhập admin, điền form (mã mới, tên, 150000, 10, Selenium), bấm `#btn-save` | `#success-msg` = "Them san pham thanh cong!", dòng mới xuất hiện | Pass |
| TC_SE_10 | CRUD – Thêm SP tên 2 ký tự | `ProductPage` | Điền tên `ab`, bấm Lưu | `#error-msg` = "Ten san pham phai tu 3-100 ky tu", không thêm | Pass |
| TC_SE_11 | Tìm kiếm sản phẩm | `ProductPage` | Nhập `logitech` vào `#search-input`, bấm `#btn-search` | Bảng chỉ còn 1 dòng `SP002` | Pass |
| TC_SE_12 | CRUD – Sửa sản phẩm | `ProductPage` | Tạo SP mới, bấm "Sua", đổi tên → "Ten sau khi sua", bấm Lưu | `#success-msg` = "Cap nhat san pham thanh cong!", tên mới trong bảng | **Fail – BUG-03** (thực tế: "Ma san pham da ton tai: …") |
| TC_SE_13 | CRUD – Xóa sản phẩm | `ProductPage` | Tạo SP mới, bấm "Xoa" | `#success-msg` = "Xoa san pham thanh cong!", dòng biến mất | Pass |

Screenshot mọi TC: `target/screenshots/*.png`, đính kèm trong `target/extent-reports/selenium-report.html`.

---

## 4. Test Report

| Bộ test | Báo cáo |
| :--- | :--- |
| JUnit 5 | `target/surefire-reports/TEST-com.demo.junit.*.xml` / `*.txt` |
| TestNG | `target/surefire-reports/index.html`, `emailable-report.html` + Extent: `target/extent-reports/testng-report.html` |
| Selenium | Extent: `target/extent-reports/selenium-report.html` + ảnh `target/screenshots/` + Surefire XML |
| CI (GitHub Actions) | Artifacts: `junit-report`, `testng-smoke-report`, `testng-report`, `selenium-report` |

---

## 5. Danh sách lỗi phát hiện (Bug Report)

| Mã | Mức độ | Mô tả | Vị trí | TC phát hiện | Gợi ý sửa (cho DEV) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| BUG-01 | Major | Điều kiện áp coupon dùng `subtotal` thay vì `afterBulk` (sai BR-DISC-03). Mua 5 × 100.000 vẫn được giảm thêm. | `DiscountService.java:36,40` | TC_JU_10, TC_JU_11 | Đổi `subtotal >= MIN_ORDER_FOR_COUPON` thành `afterBulk >= MIN_ORDER_FOR_COUPON` |
| BUG-02 | Critical (bảo mật) | `doPost` không kiểm tra đăng nhập (sai BR-PROD-01): người chưa đăng nhập vẫn thêm/sửa được sản phẩm. | `ProductServlet.doPost` | TC_TN_14 | Thêm `if (!isAuthenticated(req)) { resp.sendRedirect(...+"/login"); return; }` đầu `doPost` |
| BUG-03 | Major | Form JSP gửi ID bằng field `productId` nhưng servlet đọc `id` → chức năng **Sửa** luôn bị coi là **Thêm mới**, báo "Ma san pham da ton tai". | `products.jsp:40` (`name="productId"`) ↔ `ProductServlet.java:51` (`getParameter("id")`) | TC_TN_15, TC_SE_12 | Thống nhất một tên field (đổi `name="id"` trong JSP hoặc đọc `productId` trong servlet) |
