# TỪ VỰNG & TRA TỪ (Phase 5, Task 2)

## Tab Từ vựng
- Ô tìm kiếm theo **chữ Hán, pinyin hoặc nghĩa tiếng Việt**.
  - Pinyin và tiếng Việt so khớp không phân biệt dấu, khoảng trắng, dấu câu và số thanh: "ni hao", "ni3 hao3", "nǐ hǎo" đều ra 你好; "xin chao" ra "xin chào"; "đ" khớp "d".
  - Gõ chữ Hán thì chỉ so với chữ Hán.
  - Xếp hạng: khớp đúng toàn bộ trước, rồi khớp phần đầu, rồi khớp chứa chuỗi (xem `VocabularySearch`).
- Ba bộ lọc: **Đã học** (mặc định), **Tất cả** (tra mọi từ có trong app, từ chưa học có nhãn "Chưa học"), **Yêu thích**. Tìm kiếm áp dụng trong bộ lọc đang chọn.
- Danh sách có chữ Hán lớn, pinyin, nghĩa, dấu ★ nếu yêu thích; chạm để mở chi tiết.

## Chi tiết từ
- Chữ Hán rất lớn, pinyin, nghĩa, loại từ, các ví dụ (chữ Hán, pinyin, nghĩa).
- Nút thêm/bỏ yêu thích.
- Tình trạng học: chưa học / đã học; nếu đã học và có lịch ôn thì hiện số lần ôn, số lần chưa nhớ và lần ôn kế tiếp (hoặc "đến hạn ôn ngay").
- Từ bản nháp (chưa rà soát) có ghi chú; từ không còn trong nội dung thì báo "không tìm thấy".

## Dữ liệu
- Bảng mới `favorite_word` (Room v5, MIGRATION_4_5, chỉ thêm bảng).
- Yêu thích không ảnh hưởng XP hay lịch ôn.
- Tra từ chạy hoàn toàn trên máy từ nội dung đã nhập (content.db), không cần mạng.

## Giới hạn hiện tại
- Chưa có phát âm (âm thanh) trong chi tiết từ: để Phase 6.
- Chưa có tra theo bộ thủ, thành phần chữ, Hán Việt (nằm trong hướng mở rộng sau MVP).
- Từ điển chỉ gồm từ có trong gói nội dung hiện tại (bài mẫu 004 có 12 từ), không phải toàn bộ HSK 3.0 Level 1.
