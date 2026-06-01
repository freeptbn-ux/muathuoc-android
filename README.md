# Mua Thuốc Android (com.makebill.android) 📱💊

Ứng dụng native Android cao cấp được thiết kế để tự động hóa quy trình trích xuất thông tin thuốc và tạo bảng kê hóa đơn Excel chuyên nghiệp. Ứng dụng là phiên bản di động hoàn chỉnh được port từ dự án "Make-Bill" Desktop, xây dựng hoàn toàn bằng **Kotlin**, **Jetpack Compose**, và **Material 3**.

---

## ✨ Tính Năng Nổi Bật

1. **Trích Xuất Thông Tin Thuốc Tự Động (Jsoup Engine)**
   * Dán liên kết hoặc mã nguồn HTML từ `trungtamthuoc.com` để tự động tách và phân tích: *Tên thuốc*, *Thương hiệu* (ví dụ: Mekophar, Hậu Giang...), *Quy cách đóng gói*.
   * Cơ chế fallback thông minh giúp quét bảng thông số và tối ưu hóa độ chính xác dữ liệu.

2. **Quản Lý Bảng Kê Linh Hoạt & Động (Reactive Billing)**
   * Thêm, sửa, xóa và thay đổi số lượng thuốc trong danh sách thanh toán theo thời gian thực.
   * **Re-indexing Engine:** Tự động đánh lại số thứ tự (STT) một cách liền mạch ngay khi có sự thay đổi trong danh sách.

3. **Xuất Báo Cáo Excel Đẳng Cấp (Apache POI Engine)**
   * Xuất hóa đơn Excel với thiết kế chuẩn Premium: sử dụng font **Inter** sang trọng, tiêu đề tô nền Slate `#E2E8F0` chuyên nghiệp, căn lề hoàn hảo và bật chế độ hiển thị lưới (Gridlines) rõ ràng.
   * Cột tự động co giãn kích thước (Auto-fit column width) tương thích với mọi kích cỡ màn hình.

4. **Tích Hợp Hệ Thống Lưu Trữ Android (Storage Access Framework - SAF)**
   * Lưu và nhập trực tiếp tệp từ máy hoặc các dịch vụ đám mây (Google Drive, OneDrive...) thông qua `DocumentPickerManager` tiện lợi và an toàn.

5. **Lưu Trữ Nội Bộ Bền Vững (Room Database)**
   * Đồng bộ hóa dữ liệu danh sách thuốc tự động thông qua SQLite Room Database và Flow/StateFlow của Kotlin Coroutines.

---

## 🛠️ Kiến Trúc & Công Nghệ Sử Dụng

* **Ngôn ngữ:** Kotlin
* **UI Framework:** Jetpack Compose & Material 3 (giao diện hiện đại, mượt mà, hỗ trợ Dark Mode)
* **Kiến trúc:** MVVM (Model-View-ViewModel) sạch sẽ và dễ bảo trì
* **Cơ sở dữ liệu:** Room Persistence Library
* **Phân tích HTML:** Jsoup
* **Xử lý Excel:** Apache POI (POI-OOXML)
* **Thư viện mạng:** OkHttp
* **Kiểm thử (Testing):** Robolectric, JUnit 4, Compose UI Testing

---

## 🚀 Hướng Dẫn Cài Đặt & Phát Triển

### Yêu Cầu Hệ Thống
* Android Studio Jellyfish (hoặc mới hơn)
* Java SDK 17 trở lên
* Thiết bị Android chạy Android 8.0 (API 26) trở lên

### Biên Dịch và Kiểm Thử
Chạy kịch bản tự động hóa E2E trong thư mục gốc (yêu cầu Python 3 & virtual environment đã được thiết lập):
```bash
python3 verify_app.py
```

Hoặc xây dựng thủ công bằng Gradle:
* **Chạy toàn bộ Unit Tests:** `./gradlew clean test`
* **Xây dựng bản Debug APK:** `./gradlew assembleDebug`
* **Xây dựng bản Release APK (Unsigned):** `./gradlew assembleRelease`

File APK sau khi build sẽ nằm ở thư mục:
* Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
* Release APK: `app/build/outputs/apk/release/app-release-unsigned.apk`

---

## 👨‍💻 Tác Giả & Bản Quyền

Dự án thuộc bản quyền của **freeptbn-ux**. Phát triển và phân phối dưới giấy phép nội bộ.
