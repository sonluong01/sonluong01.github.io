# Tủ sách

Offline HTML book reader (PWA). Vanilla JS, no build step — see [CLAUDE.md](CLAUDE.md) for structure and conventions.

```bash
python3 -m http.server 8000 --bind 127.0.0.1     # http://127.0.0.1:8000
```

## Đọc trên web và Android

- Vào **Khám Phá** để chọn sách. **Tủ Sách** có lịch sử và dấu trang theo chương. **Xếp Hạng** sắp xếp sách theo số chương đã đọc.
- Bánh răng mở cài đặt chung. Trong chương, chạm giữa màn hình để mở bảng điều khiển hoặc bấm tên chương để xem mục lục. Khi lật trang, vuốt ngang, chạm hai bên hoặc dùng phím mũi tên. Khi cuộn dọc, kéo thêm ở cuối chương để sang chương sau.
- Trình đọc ưu tiên Avenir Next nếu máy có sẵn, dùng Nunito nhúng trong web khi cần. Nút Nghe cần trình duyệt hỗ trợ giọng tiếng Việt ngoại tuyến.
- Đăng nhập ở **Tài Khoản** để đồng bộ tiến độ với [bản Android Kotlin](kotlin/README.md). Dấu trang và tùy chỉnh hiển thị lưu riêng trên từng máy.

## Book sources

Books added on 2026-12-18 were downloaded from Internet Archive and converted with the `docx-to-book` skill; plans are in [.claude/skills/docx-to-book/plans/](.claude/skills/docx-to-book/plans/). Most come from two collections: [dao_gia_khi_cong](https://archive.org/details/dao_gia_khi_cong) (EPUB) and [taichinow-vi-translations](https://archive.org/details/taichinow-vi-translations) (HTML, Vietnamese translations by TaichiNOW). The full search list is in [research/internet-archive-dao-khi-cong-thien.md](research/internet-archive-dao-khi-cong-thien.md).

| Folder | Book (`books/<id>`) | Download |
| --- | --- | --- |
| Đạo gia kinh điển | Trang Tử và Nam Hoa Kinh (`trang-tu-nam-hoa-kinh`) | [Trang-Tu-va-Nam-Hoa-Kinh-Nguyen-Hien-Le.epub](https://archive.org/download/dao_gia_khi_cong/Trang-Tu-va-Nam-Hoa-Kinh-Nguyen-Hien-Le.epub) |
| | Liệt Tử và Dương Tử (`liet-tu`) | [Liet-Tu-va-Duong-Tu-Xung-Hu-Chan-Kinh-Nguyen-Hien-Le.epub](https://archive.org/download/dao_gia_khi_cong/Liet-Tu-va-Duong-Tu-Xung-Hu-Chan-Kinh-Nguyen-Hien-Le.epub) |
| | Thanh Tĩnh Kinh (`thanh-tinh-kinh`) | [Thanh-Tinh-Kinh_Lao_Tu.epub](https://archive.org/download/dao_gia_khi_cong/Thanh-Tinh-Kinh_Lao_Tu.epub) |
| | Tử Thanh Chỉ Huyền Tập (`tu-thanh-chi-huyen-tap`) | same file as Thanh Tĩnh Kinh (its last 14 sections) |
| | Huỳnh Đình Kinh (`huynh-dinh-kinh`) | [huynh-dinh-kinh-nvt.epub](https://archive.org/download/dao_gia_khi_cong/huynh-dinh-kinh-nvt.epub) |
| | Tham Đồng Khế Trực Chỉ (`tham-dong-khe`) | [tham-dong-khe-nvt.epub](https://archive.org/download/dao_gia_khi_cong/tham-dong-khe-nvt.epub) |
| | Chú Giải Ngộ Chân Thiên (`ngo-chan-thien`) | [ngo-chan-thien-chu-giai.epub](https://archive.org/download/dao_gia_khi_cong/ngo-chan-thien-chu-giai.epub) |
| Khí công | Dịch Cân Kinh & Tẩy Tủy Kinh (`dich-can-kinh`) | [vi_yang_jwing_ming_damo_muscle_tendon_vi.html](https://archive.org/download/taichinow-vi-translations/vi_yang_jwing_ming_damo_muscle_tendon_vi.html) |
| | Khí Công Thiền Định — Tiểu Chu Thiên (`tieu-chu-thien`) | [vi_yang_jwing_ming_qigong_med_small_circ_vi.html](https://archive.org/download/taichinow-vi-translations/vi_yang_jwing_ming_qigong_med_small_circ_vi.html) |
| | Khí Công Thiền Định — Thai Tức (`thai-tuc`) | [vi_yang_jwing_ming_qigong_med_embryonic_vi.html](https://archive.org/download/taichinow-vi-translations/vi_yang_jwing_ming_qigong_med_embryonic_vi.html) |
| | Khí Công Đại Chu Thiên, bản tóm lược (`dai-chu-thien`) | [vi_yang_jwing_ming_qigong_grand_circulation_vi.html](https://archive.org/download/taichinow-vi-translations/vi_yang_jwing_ming_qigong_grand_circulation_vi.html) |
| | Bồi Dưỡng Chân Khí (`boi-duong-chan-khi`) | [vi_stuart_olson_cultivating_the_chi_chen_kung_vi.html](https://archive.org/download/taichinow-vi-translations/vi_stuart_olson_cultivating_the_chi_chen_kung_vi.html) |
| | Ngũ Cầm Hí (`ngu-cam-hi`) | [vi_wuqinxi_vi.html](https://archive.org/download/taichinow-vi-translations/vi_wuqinxi_vi.html) |
| Thiền | Mặt Hồ Tĩnh Lặng (`mat-ho-tinh-lang`) | [Mat-ho-tinh-lang-TS-Ajahn-Chah-Khanh-Hy-dich.pdf](https://archive.org/download/mat-ho-tinh-lang-ts-ajahn-chah-khanh-hy-dich/Mat-ho-tinh-lang-TS-Ajahn-Chah-Khanh-Hy-dich.pdf) |
| | Thiền Ngay Bây Giờ (`thien-ngay-bay-gio`) | [ThienNgayBayGio_Goenka.pdf](https://archive.org/download/thien-ngay-bay-gio-goenka/ThienNgayBayGio_Goenka.pdf) |
| | 101 Câu Chuyện Thiền (`101-cau-chuyen-thien`) | [vi_zen_flesh_zen_bones_vi.html](https://archive.org/download/taichinow-vi-translations/vi_zen_flesh_zen_bones_vi.html) |
| | Vô Môn Quan (`vo-mon-quan`) | [vi_zen_classic_koans_vi.html](https://archive.org/download/taichinow-vi-translations/vi_zen_classic_koans_vi.html) |

Not converted: [Căn Bản Thiền Minh Sát](https://archive.org/download/thienminhsat-final-pages-391/thienminhsat-final-pages-391.pdf) (scanned images, no text layer) and [Kim Hoa Tông Chỉ](https://archive.org/download/dao_gia_khi_cong/thai_at_kim_hoa_tong_chi.pdf) (diacritics stored as separate glyphs, text extracts garbled).

The earlier books (Nội Công Tâm Pháp, Bát Đoạn Cẩm, Võ Đang Thái Cực Quyền, Đạo Đức Kinh) were converted from local files; their sources are not recorded here.
