# WRITING — Bảng tập viết (Phase 6 / Task 3)

- Vào từ chi tiết từ: nút "Tập viết chữ này". Từ nhiều chữ có nút chuyển chữ trước/sau; mỗi chữ có bảng riêng trong phiên (không lưu khi thoát).
- Ô vuông có đường chữ thập nét đứt; chữ mẫu mờ vẽ bằng font của máy (bật/tắt để tô theo hoặc viết theo trí nhớ). Có Xoá nét cuối, Xoá hết, đếm số nét đã vẽ.
- Toạ độ nét lưu chuẩn hoá 0..1 (`WritingBoard`, `StrokePoint`) nên xoay màn hình không méo.
- GIỚI HẠN (đã nói trong app): không chấm đúng/sai, không biết thứ tự nét chuẩn, không hoạt ảnh nét. Chưa dùng Make Me a Hanzi / Hanzi Writer vì chưa rà giấy phép từng file; không bundle dữ liệu nét nào.
- Test: WritingBoardTest (vòng đời nét, undo, clear). Phần vẽ/cảm ứng chưa có test tự động (cần thử trên máy).
