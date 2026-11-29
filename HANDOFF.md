# HANDOFF — HANZI JOURNEY

Date: 2026-11-28
Project version: 0.0.15-phase6

## Current phase and task
- Phase 6 Task 3 (bảng tập viết tự do) xong về mã, CHƯA build. Task 1 (TTS) và Task 2 (Pinyin) chờ xác nhận build/thử máy.
- Phase 6 Task 2 (luyện Pinyin) xong về mã, CHƯA build. Task 1 (TTS) đang chờ người dùng xác nhận build/thử trên máy.
- Phase 6 Task 1 (âm thanh TTS) xong về mã, CHƯA build. Phase 5 Task 2 (tab Từ vựng): người dùng báo Actions xanh và đã test xong (29/11/2026).
- Phase 5, Task 2 xong về mã (chưa xác nhận build): tab Từ vựng (tìm kiếm, bộ lọc, chi tiết, yêu thích). Phase 5 Task 1 (ôn tập): người dùng báo Actions xanh và đã test thành công.

## Completed
- Phase 0–2: xong, Actions xanh. Phase 3 Task 1 (trình học v1): Actions xanh, người dùng đã thử bài 004 trên máy (Redmi 15C).
- Phase 3 Task 2: trộn đáp án (ExerciseOptions + ExerciseOptionsTest), giao diện lớn hơn/đỡ trống (PracticeStep, LessonScreen, LessonSteps, LessonLayout.CenteredScroll), dấu ✓/✗, thanh tiến độ tự vẽ, màu container trong Theme, nền trang trí ScatteredIcons (emoji rải mờ, theo yêu cầu người dùng; bỏ ý tưởng ảnh linh vật).

## Files created / modified (Phase 6 Task 3)
- Mới: domain/writing/WritingBoard.kt, ui/writing/WritingViewModel.kt, ui/screens/WritingScreen.kt, test domain/writing/WritingBoardTest.kt, docs/WRITING.md.
- Sửa: WordDetailScreen (thêm tham số onOpenWriting + nút), HanziAppRoot (route "write/{wordId}"), strings.xml, build.gradle.kts (0.0.15), CHANGELOG.

## Files created / modified (Phase 6 Task 2)
- Mới: domain/pinyin/{PinyinData,PinyinTones,PinyinPractice}.kt, ui/pinyin/PinyinPracticeViewModel.kt, ui/screens/PinyinPracticeScreen.kt, test domain/pinyin/PinyinPracticeTest.kt, docs/PINYIN.md.
- Sửa: HanziAppRoot (route "pinyin"), LearnScreen (nút vào + tách LearnContent), strings.xml, build.gradle.kts (0.0.14), CHANGELOG.

## Files created / modified (Phase 6 Task 1)
- Mới: domain/audio/SpeechStatus.kt, data/audio/TtsSpeechPlayer.kt, ui/components/SpeakButton.kt, test domain/audio/SpeechLanguageCheckTest.kt, docs/AUDIO.md.
- Sửa: AppContainer (speechPlayer), WordDetailScreen, LessonSteps (nút nghe), ProfileViewModel/ProfileScreen (công tắc Âm thanh), AndroidManifest (queries TTS), strings.xml, build.gradle.kts (0.0.13), CHANGELOG.

## Files created / modified (Phase 5 Task 2)
- Mới: domain/vocabulary/VocabularySearch.kt, ui/vocabulary/{VocabularyViewModel,WordDetailViewModel}.kt, ui/screens/WordDetailScreen.kt, test domain/vocabulary/VocabularySearchTest.kt, docs/VOCABULARY.md.
- Sửa: ContentDao (getAllVocabulary), ContentRepository (allVocabulary), HanziDatabase (v5 + MIGRATION_4_5), ProgressEntities/ProgressDao (favorite_word, observe*), ProgressStore/RoomProgressStore/ProgressRepository (favorite, learned ids, review item), VocabularyScreen (viết lại), HanziAppRoot (word/{wordId}), strings.xml, ProgressRepositoryTest, version 0.0.12.

## Files created / modified (Phase 5 Task 1)
- Mới: domain/review/{ReviewScheduler,ReviewSession}.kt, ui/review/ReviewViewModel.kt, ui/components/DueReviewCard.kt, test domain/review/{ReviewSchedulerTest,ReviewSessionTest}.kt, docs/REVIEW.md.
- Sửa: HanziDatabase (v4 + MIGRATION_3_4), ProgressEntities/ProgressDao, ProgressStore/RoomProgressStore, ProgressRepository (review API, từ mới vào lịch, helper thành tích), ProgressModels (totalReviews), XpRules, MissionsAndAchievements (REVIEWS_100), ContentRepository.vocabulary(), ReviewScreen (viết lại), HomeScreen, HanziAppRoot (goToTab), ProgressViewModel (dueCount), ProgressTexts, MissionsAndAchievementsCards, strings.xml, ProgressRepositoryTest, version 0.0.11.

## Files created / modified (Phase 4 Task 2)
- Mới: domain/progress/MissionsAndAchievements.kt, ui/components/{ProgressTexts,MissionsAndAchievementsCards}.kt, test MissionsAndAchievementsTest.kt.
- Sửa: HanziDatabase (v3 + MIGRATION_2_3), ProgressEntities/ProgressDao, ProgressStore/RoomProgressStore, ProgressRepository (completeLesson nhận vocabularyIds + catalog; ensureTodayMissions), ProgressModels, ContentRepository (catalog), ContentLoader (Mutex), LessonViewModel, LessonScreen, ProgressViewModel, HomeScreen, ProfileScreen, strings.xml, ProgressRepositoryTest (viết lại), version 0.0.10.

## Files created / modified (Phase 4 Task 1)
- Mới: domain/progress/{ProgressModels,XpRules,LevelRules,StreakCalculator}.kt, data/progress/{ProgressStore,ProgressRepository,RoomProgressStore}.kt, data/local/{ProgressEntities,ProgressDao}.kt, ui/progress/ProgressViewModel.kt, ui/components/ProgressSummaryCard.kt, 3 file test, docs/PROGRESS.md.
- Sửa: HanziDatabase.kt (v2 + migration), AppContainer.kt, LearnViewModel/LearnScreen, LessonViewModel/LessonScreen (lưu khi xong, hiện XP), HomeScreen, ProfileScreen, strings.xml, version 0.0.9.

## Files created / modified (Task 3)
- Mới: domain/lesson/Matching.kt. Sửa: ExerciseChecker.kt, ExerciseOptions.kt, ContentValidator.kt, ui/lesson/PracticeStep.kt (MatchingInput), ScatteredIcons.kt (thưa/mờ), strings.xml, tools/validate_pack.py, content_authoring/lesson_004.json + gói mẫu (12 bài tập), 4 file test, docs (CONTENT_PACK_FORMAT, LESSON_PLAYER), version 0.0.8.

## Files created / modified (Task 2)
- Mới: domain/lesson/ExerciseOptions.kt, ui/components/ScatteredIcons.kt, ui/lesson/LessonLayout.kt, test ExerciseOptionsTest.kt.
- Sửa: ui/lesson/PracticeStep.kt, LessonScreen.kt, LessonSteps.kt, ui/components/HanziButton.kt, ui/theme/Theme.kt, app/build.gradle.kts (version 0.0.7), docs/LESSON_PLAYER.md, CHANGELOG.md.

## Build and tests actually run
- Python validator/pack: đạt ở các lần chạy trước.
- Phase 4 Task 1: Python không liên quan; Kotlin/Gradle CHƯA biên dịch/chạy ở môi trường tạo file. Actions sẽ chạy test mới.
- Python Task 3: build_pack.py và validate_pack.py chạy trên gói mẫu mới: 12 bài tập, 0 lỗi, 0 cảnh báo.
- Kotlin/Gradle Task 3: CHƯA biên dịch/chạy ở môi trường tạo file (không có Kotlin/Android SDK); chỉ kiểm tra cân bằng ngoặc. Actions sẽ chạy unit test + build.

## Known issues
- Phase 6 Task 3: Kotlin CHƯA biên dịch; cảm ứng vẽ chưa thử trên máy (nếu cuộn trang giành mất nét vẽ thì xem WritingScreen pointerInput). Không lưu nét khi thoát. Không có dữ liệu/thứ tự nét (cố ý, chờ rà giấy phép).
- Phase 6 Task 2: Kotlin CHƯA biên dịch. Dữ liệu Pinyin soạn tay chưa có người biết tiếng Trung rà soát. Luyện Pinyin chưa tính XP/lưu kết quả. LearnScreen đổi chữ ký hàm (thêm onOpenPinyin).
- Phase 6 Task 1: Kotlin CHƯA biên dịch/chạy ở môi trường tạo file; chỉ Actions mới chạy test. Chưa thử TTS trên Redmi 15C: chưa biết máy có giọng tiếng Trung không. ReviewScreen chưa có nút nghe.
- Migration Room 1→2 chưa có test nâng cấp trên máy (cần instrumented test, dự kiến Phase 7); nếu app crash khi mở sau khi cài đè bản cũ, đó là chỗ đầu tiên cần xem (thử xóa dữ liệu app để xác nhận).
- Chưa có XP checkpoint, khóa bài theo prerequisite.
- Migration 4→5 (chỉ thêm bảng favorite_word) chưa test trên máy. Chưa có âm thanh phát âm trong chi tiết từ (Phase 6). Từ điển chỉ có 12 từ của bài mẫu.
- Migration 3→4 (có INSERT...SELECT bù review_item từ learned_word) chưa test trên máy. Đánh giá ôn là tự chấm.
- Migration 2→3 cũng chưa test trên máy. Bài học xong ở bản 0.0.9 chưa có dòng trong learned_word (học lại để bù).
- Emoji nền phụ thuộc font emoji của máy (máy rất cũ có thể hiện ô vuông); chưa xem thực tế trên máy.
- Chưa có listening; chưa lưu tiến độ; chưa âm thanh.
- Bài mẫu 004 là bản nháp chưa rà soát; bài sắp xếp câu chỉ 2 mảnh nên quá dễ (cần nội dung dài hơn khi soạn bài thật); 店/饺 ngoài 246 chữ; khóa đề cương PROVISIONAL; repo có thể còn Public; giấy phép danh sách từ chưa rõ.

## Decisions that must remain unchanged
- Android Native / Kotlin / Compose; Vietnamese-first; gamified UI; HSK 3.0 track; không AI/backend/API trả phí/login/ads/Premium; offline-first.

## Exact next task
- Xác nhận Actions xanh cho 0.0.15; thử vẽ: chi tiết từ > "Tập viết chữ này": vẽ nhiều nét, xoá nét cuối, xoá hết, ẩn/hiện chữ mẫu, từ 2 chữ (vd 你好) chuyển chữ, xoay máy. Sau đó Phase 6 Task 4: rà giấy phép dữ liệu nét (Make Me a Hanzi, Hanzi Writer) và ghi vào THIRD_PARTY_NOTICES, CHỈ tài liệu, chưa tích hợp; rồi đóng Phase 6.

## Context for next Claude session
Read CLAUDE.md, docs/PRD.md, docs/PHASES.md and this file before changing code.
