# AUDIO — Phát âm (Phase 6 / Task 1)

- Dùng Android TextToSpeech làm phương án dự phòng (PRD 5.9, 11). Không bundle file âm thanh nào, nên chưa có giấy phép bên thứ ba mới.
- `SpeechPlayer` (domain) / `TtsSpeechPlayer` (data): khởi tạo lười khi bấm nghe lần đầu; `setLanguage(zh_CN)`; kết quả đổi thành `SpeechStatus` (READY, NO_CHINESE_VOICE, ENGINE_UNAVAILABLE).
- `SpeakButton`: có ở chi tiết từ (từ + ví dụ) và bước học từ/ngữ pháp trong bài. Tôn trọng công tắc "Âm thanh" ở Hồ sơ.
- Fallback rõ ràng: không có giọng/bộ đọc thì hiện thông báo tiếng Việt, không giả vờ phát được.
- Giới hạn: giọng đọc phụ thuộc máy; chưa dùng cho bài nghe chấm điểm (cần bản thu chuẩn có giấy phép). Chưa có bài tập nghe.
