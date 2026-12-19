# Đăng nhập & đồng bộ tiến độ đọc (Supabase)

Tủ sách vẫn chạy đủ offline bằng `localStorage`. Phần này là **tuỳ chọn**: thêm một
database PostgreSQL miễn phí để chương đã đọc ✓ và vị trí đang đọc theo bạn sang
máy khác, khoá bằng đăng nhập email + mật khẩu. Làm một lần, ~10 phút.

Không cài gì thêm: app gọi thẳng REST của Supabase bằng `fetch`, không thư viện,
không CDN (một thẻ `<script>` ngoài origin sẽ hỏng ngay khi mất mạng).

## Dự án đang dùng

Tủ Sách dùng dự án `tu-sach` (`skyierjvbpujsoorvtxe`). Bảng `public.reading_progress` đã có sẵn. Bỏ qua bước tạo dự án và chạy SQL khi dùng dự án này.

- Trên Samsung, mở Tủ Sách → Tài Khoản. Đăng nhập tài khoản đọc sách sẽ gộp tiến độ trên máy vào tài khoản đó. Khi kết thúc một chương, quay lại trang thông tin sách để đồng bộ. Có thể chọn Đồng bộ ngay.
- Trên web, mở biểu tượng đám mây và đăng nhập cùng tài khoản. Để thử bản web trong repo, chạy `python3 -m http.server 8080 --bind 127.0.0.1` từ thư mục gốc và mở `http://127.0.0.1:8080/`. Chỉ chạy trên máy cá nhân.
- Đăng nhập CLI dành cho quản trị dự án. Bạn vẫn cần đăng nhập riêng trong ứng dụng.
- Từ repo đã liên kết, chạy `supabase db query --remote --read-only --file supabase/verify.sql` để xem số bản ghi và quyền. Kiểm tra RLS bật, chính sách chỉ áp dụng cho người sở hữu, và vai trò anon không có quyền đọc hay ghi.
- Web và bản Kotlin dùng giá trị công khai trong `config.js`. Khi thay đổi dự án, cần cập nhật bản web đang triển khai và build lại APK. Đừng đưa thông tin đăng nhập hay khóa bí mật vào file này.

## 1. Tạo project Supabase

1. Vào https://supabase.com → **Start your project** → đăng ký.
2. **New project** → tên gì cũng được (`tu-sach`), đặt mật khẩu database mạnh
   (hằng ngày không dùng tới), region **Southeast Asia (Singapore)**.
3. Chờ ~1 phút cho project khởi tạo.

## 2. Tạo bảng

**SQL Editor → New query** → dán toàn bộ [`supabase/schema.sql`](supabase/schema.sql)
→ **Run**. Thấy "Success. No rows returned" là xong.

Bảng `reading_progress` một dòng cho mỗi (tài khoản, sách), bật sẵn Row Level
Security nên mỗi tài khoản chỉ đọc/ghi được dòng của chính mình.

## 3. Bật đăng nhập bằng email

1. **Authentication → Sign In / Up → Email** — đảm bảo Email đang bật.
2. Giữ xác nhận email khi đăng ký. Nếu dùng tài khoản có sẵn, giữ `allowSignup: false` trong `config.js` và đăng nhập bằng tài khoản đó.

## 4. Nối vào app

**Project Settings → API**, copy **Project URL** và key **anon public**
(hoặc **publishable**), rồi điền vào [`config.js`](config.js):

```js
window.SUPABASE_CFG = {
  url: 'https://abcdefgh.supabase.co',
  anonKey: 'eyJhbGciOi…',
  allowSignup: true,
};
```

Khi dùng chung dự án với ứng dụng khác, giữ nguyên cài đặt đăng ký của dự án.
Nút **☁** trên đầu tủ sách mở đăng nhập. Chỉ bật `allowSignup` nếu muốn hiện nút tạo tài khoản trên web.

## Kiểm tra khi cấu hình lại

- Kiểm tra trạng thái và mã dự án trong Dashboard trước khi thay URL. Khi DNS trả về NXDOMAIN, kiểm tra dự án cũ trước để giữ tài khoản và lịch sử.
- Chạy `node supabase/check.cjs` với Node 20 trở lên. Lệnh chỉ kiểm tra URL, khóa công khai, dịch vụ đăng nhập và tên cột bằng truy vấn không trả dữ liệu. Nếu dự án chặn truy cập ẩn danh vào bảng, phải đăng nhập để xác nhận bảng hoạt động.
- Web đọc `config.js` trực tiếp. Kotlin lấy file này khi build. Khi đổi dự án, đăng xuất khỏi dự án cũ trước và đăng nhập lại trên từng máy.
- Chạy `node --test supabase/sync.test.cjs` để thử đồng bộ bằng dữ liệu giả. Sau khi đăng nhập, đọc một đoạn trên máy thứ nhất, đồng bộ rồi kiểm tra chương và vị trí trên máy thứ hai.

Key `anon` sinh ra để công khai, commit thoải mái — dữ liệu được bảo vệ bằng Row
Level Security chứ không phải bằng cách giấu key.

**Đổi `config.js` hay `sync.js` thì phải bump `CACHE` trong [`sw.js`](sw.js)**,
nếu không service worker vẫn trả bản cũ đã cache.

## 5. Dùng

- Nút **☁** ở đầu tủ sách là trạng thái đồng bộ: `☁` xám (chưa đăng nhập),
  `⟳` (đang đồng bộ), `☁` viền đậm (đã đồng bộ), `⚠` (lỗi — bấm vào xem lý do).
- Máy nào cũng đăng nhập cùng tài khoản đó là xong.
- Web tải và gộp tiến độ trước khi đẩy thay đổi khoảng 4 giây sau mỗi lần lưu; kéo về lúc mở app, lúc đăng nhập,
  lúc quay lại tab sau hơn 1 phút, và khi bấm **Đồng bộ ngay**.
- Offline vẫn đọc và vẫn ghi tiến độ như thường; có mạng lại thì lần lưu sau tự đẩy.

## Luật trộn (khi hai máy cùng đọc)

- **Chương đã đọc ✓ lấy hợp của hai bên** — dấu ✓ không bao giờ mất vì đồng bộ.
- **Vị trí đang đọc** theo bên có `updatedAt` mới hơn. Cuốn đang mở trong trình
  đọc thì máy này luôn thắng, không bị nhảy chỗ giữa chừng.
- **Xoá khỏi lịch sử** ghi một "bia mộ" trong `reader-progress-del` (localStorage)
  rồi xoá dòng trên server ở lần đẩy kế tiếp. Thiếu bia mộ thì lần kéo về sau sách
  vừa xoá sẽ mọc lại. Bia mộ tự hết hạn sau 90 ngày. Nếu máy kia đọc tiếp cuốn đó
  *sau* lúc bạn xoá, nó được nhận lại — đọc mới thắng xoá cũ.
- **"Đọc lại từ đầu"** ghi `resetAt`, xoá luôn phần ✓ mà máy kia lưu *trước* lúc reset.

## Ghi chú

- Chỉ tiến độ đọc được đồng bộ. Theme, cỡ chữ và cache nội dung sách (IndexedDB)
  vẫn thuộc về từng máy.
- Đăng xuất **không** xoá lịch sử đọc trên máy.
- Sách vẫn do server sở hữu qua [`books/library.json`](books/library.json); tài
  khoản không thêm/sửa/xoá được sách.
- Không điền `config.js` thì app chạy y như trước, nút ☁ chỉ hiện hướng dẫn.
