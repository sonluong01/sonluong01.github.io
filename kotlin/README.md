# Tủ Sách Kotlin

Ứng dụng Jetpack Compose độc lập, mã gói `vn.tusach.reader`. Dùng Android SDK 36, Build Tools 36 và JDK 17 trở lên. Từ thư mục này chạy

```sh
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

Gradle đóng gói danh mục, mục lục và các chương từ `../books`. Cần build và cập nhật APK để nhận sách mới. Dấu trang theo chương và cài đặt lưu riêng trên máy. Sau khi đăng nhập ở Tài Khoản, ứng dụng đồng bộ tiến độ với Supabase của web khi mở ứng dụng hoặc rời trang đọc. Có thể bấm Đồng bộ ngay. Chỉ đăng nhập tài khoản của mình vì tiến độ trên máy sẽ được gộp vào tài khoản. Bản release cá nhân dùng khóa debug cục bộ. Cài đè cùng khóa để giữ dữ liệu.

Nếu có `../NovelFever-1.4.4/base.apk` hoặc biến môi trường `READER_FONT_APK` trỏ tới APK cá nhân, tác vụ art lấy phông Avenir Next. Nếu thiếu, dùng phông hệ thống. Chỉ phân phối khi có quyền sử dụng phông và sách.

Chạm giữa trang để mở bảng điều khiển. Kéo thêm qua đầu hoặc cuối chương rồi thả để đổi chương. Nút Nghe dùng giọng tiếng Việt ngoại tuyến có sẵn trên máy, nghe hết chương thì đánh dấu đã đọc và tự sang chương sau. Tốc độ, tông giọng và hẹn giờ tắt nằm trong Cài đặt. Khi rời trình đọc, đổi chương bằng tay hoặc đưa ứng dụng xuống nền, âm thanh sẽ dừng. Màn hình luôn sáng khi đang đọc.

Bánh răng ở menu chính mở Cài đặt với đoạn văn xem trước. Cài đặt này dùng chung với bánh răng trong chương. Khi lật trang, vuốt ngang hoặc chạm hai bên để chuyển trang. Chạm giữa để mở bảng Thông tin.
