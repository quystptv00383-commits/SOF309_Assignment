# HƯỚNG DẪN CHẠY BÀI LÀM (IntelliJ IDEA)

## 1. Mở project
1. IntelliJ → **File → Open…** → chọn thư mục project (chứa `pom.xml`) → **Open as Project** → **Trust Project**.
2. Chờ IntelliJ tải thư viện Maven (thanh tiến trình góc dưới).
3. **File → Project Structure → Project → SDK**: chọn JDK **17 trở lên** (đã kiểm tra với JDK 21 và 25).

## 2. Chạy ứng dụng
* Mở `src/main/java/com/demo/AppServer.java` → bấm ▶ cạnh `main` → mở http://localhost:8080
* Tài khoản: `admin / Admin@123`, `sinhvien / Sv@12345`, khóa: `lockeduser / Lock@123`.
* Lưu ý: cần build trước (`mvn compile` hoặc Build → Build Project) vì server đọc `target/classes`.

## 3. Chạy test

### Cách 1 — Cửa sổ Maven (bên phải)
**Maven → Profiles** tick đúng **một** profile (`junit` / `testng` / `selenium`) → **Lifecycle → test**.

### Cách 2 — Terminal của IntelliJ
```bash
mvn test -Pjunit                     # JUnit 5 (Service)
mvn test -Ptestng                    # TestNG toàn bộ
mvn test -Ptestng -Dgroups=smoke     # TestNG chỉ group smoke
mvn test -Pselenium                  # Selenium (tự bật AppServer nếu cổng 8080 trống)
mvn test -Pselenium -Dheadless=false # Selenium, hiện cửa sổ Chrome để xem
```
Nếu máy chưa có lệnh `mvn`, dùng Maven đi kèm IntelliJ (cửa sổ Maven) hoặc cài Maven và thêm vào PATH.

### Cách 3 — Chạy trực tiếp từng class
Click chuột phải vào `DiscountServiceTest`, `LoginServletTestNG`, `testng.xml`, `LoginSeleniumTest`… → **Run**.

## 4. Kết quả mong đợi (đúng như đã chạy thật)

| Bộ | Tổng | Pass | Fail (do bug DEV) |
| :--- | :---: | :---: | :--- |
| JUnit (`-Pjunit`) | 59 lượt / 38 TC | 57 | TC_JU_10, 11 (BUG-01) |
| TestNG (`-Ptestng`) | 15 | 13 | TC_TN_14 (BUG-02), TC_TN_15 (BUG-03) |
| TestNG smoke | 5 | 5 | — |
| Selenium (`-Pselenium`) | 13 | 12 | TC_SE_12 (BUG-03) |

Maven báo `BUILD FAILURE` ở 3 bộ trên là **đúng**: đó là bug thật của code DEV, đã ghi trong `testcase.md` mục 5.

## 5. Xem report (mở bằng trình duyệt)

| Report | File |
| :--- | :--- |
| JUnit Surefire | `target/surefire-reports/*.txt`, `TEST-*.xml` |
| TestNG HTML | `target/surefire-reports/index.html`, `emailable-report.html` |
| TestNG Extent | `target/extent-reports/testng-report.html` |
| Selenium Extent + ảnh | `target/extent-reports/selenium-report.html`, `target/screenshots/` |

Mỗi lần chạy một profile sẽ ghi đè `target/surefire-reports` — muốn xem report của bộ nào thì chạy bộ đó trước khi mở.

## 6. GitHub Actions (Y5)
* Push lên `main` → tab **Actions** → workflow **Mini Shop Tests** chạy 4 job: `junit`, `testng-smoke`, `testng`, `selenium`.
* Chạy tay: **Actions → Mini Shop Tests → Run workflow** (có ô `smoke_only`).
* Tải report: mở 1 lần chạy → mục **Artifacts** ở cuối trang.

## 7. Bảng trình bày khi bảo vệ

| Báo cáo / Trình bày | JUnit | TestNG | Selenium |
| :--- | :--- | :--- | :--- |
| **Testcase** | 38 TC (TC_JU_01–38) trong `testcase.md` §1 | 15 TC (TC_TN_01–15), 5 TC `smoke` §2 | 13 TC: Register 3, Login 5, CRUD/Search 5 §3 |
| **Các class đã code** | `DiscountServiceTest`, `AuthServiceTest`, `ProductServiceTest` | `ServletTestBase`, `LoginServletTestNG`, `RegisterServletTestNG`, `ProductServletTestNG`, `ExtentTestNGListener` + `testng.xml` | `BasePage`, `LoginPage`, `RegisterPage`, `ProductPage` + `BaseSeleniumTest`, `RegisterSeleniumTest`, `LoginSeleniumTest`, `ProductSeleniumTest` |
| **Kết quả & Report** | 57/59 Pass, Surefire Report | 13/15 Pass, smoke 5/5, TestNG HTML + Extent | 12/13 Pass, Extent + screenshot |

## 8. Đóng gói nộp LMS
Nén project (bỏ thư mục `target/`, `.idea/`) thành `<Ten>_SOF309_Assignment.zip`, kèm `testcase.md`, `docs/`.
