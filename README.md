# Mochi Blocks

Ứng dụng trò chơi xếp khối 8×8 chạy hoàn toàn **ngoại tuyến (offline)** trên Android, được xây dựng bằng **Kotlin** và **Jetpack Compose** theo phong cách **nền tối dịu mắt kết hợp khối bánh mochi pastel dễ thương**.

---

## Ý tưởng

**Mochi Blocks** kết hợp lối chơi giải đố xếp khối cổ điển trên bảng 8×8 với thẩm mỹ nền tối hiện đại, thư giãn và nổi bật:
- **Nền tối tím than dịu mắt** (`#151120` – `#1D172B`) điểm xuyết các quầng sáng pastel mềm và chữ màu kem sáng tương phản cao, đọc cực kỳ rõ trong mọi điều kiện ánh sáng.
- **Các khối mochi pastel bo tròn căng mềm** với 4 sắc màu nổi bật trên nền tối: **hồng phấn**, **xanh bạc hà**, **tím lavender** và **vàng bơ**.
- **Bộ biểu tượng đồng bộ phong cách mochi**: Adaptive icon là khối mochi hồng mặt cười dễ thương trên nền tím than, cùng các icon vẽ trực tiếp bằng Compose Canvas (không dùng thư viện ngoài) cho điểm hiện tại, điểm cao nhất, hộp thoại thua và nút **Chơi lại**.
- Toàn bộ giao diện bằng **tiếng Việt**, tối ưu cho màn hình dọc, không cần kết nối mạng, không dùng API key và không phụ thuộc thư viện ngoài không cần thiết.

---

## Chức năng chính

### Luật chơi
- **Lưới 8×8**: Người chơi kéo và thả từng khối mochi vào các ô trống bên trong lưới.
- **3 khối ngẫu nhiên mỗi lượt**: Gồm đầy đủ các nhóm hình **1 ô**, **thanh 2–5 ô** (ngang/dọc), **vuông 2×2 và 3×3**, **chữ L**, **chữ T** và **chữ Z**. Khối có hướng cố định, không thể xoay.
- **Phát khối mới**: Khi đặt hết cả 3 khối trong khay chờ, hệ thống tự động phát 3 khối ngẫu nhiên mới.
- **Xóa hàng và cột**: Khi bất kỳ hàng ngang hoặc cột dọc nào đầy đủ 8 ô, toàn bộ hàng/cột đó sẽ phát sáng và mờ dần rồi bị xóa. Hỗ trợ xóa đồng thời nhiều hàng và nhiều cột trong cùng một nước đi.
- **Điều kiện thua**: Khi không còn vị trí hợp lệ nào trên lưới cho tất cả các khối còn lại trong khay, trò chơi kết thúc và hiển thị hộp thoại tổng kết điểm cùng nút **Chơi lại**.

### Chế độ chơi & Độ khó tăng dần
- **Màn hình chọn 3 chế độ** ngay khi mở ứng dụng: **Dễ**, **Trung bình** và **Khó**, hiển thị điểm cao nhất riêng của từng chế độ và cho phép quay lại chọn chế độ bất cứ lúc nào.
- **Chơi liên tục, khó dần theo điểm (không chia màn)**: Khi điểm vượt các mốc quy định, tỷ lệ xuất hiện khối lớn và khối hình phức tạp sẽ tăng dần, đồng thời hiển thị **giao diện chúc mừng phong cách mochi** (mochi mặt cười, pháo giấy pastel và mốc điểm vừa đạt, mỗi mốc chỉ hiện một lần trong ván, giữ nguyên bảng và điểm hiện tại):
  - **Dễ**: Tăng độ khó chậm sau mỗi **500 điểm**, ban đầu chủ yếu là các khối nhỏ.
  - **Trung bình**: Tăng độ khó sau mỗi **300 điểm** với nhịp chơi cân bằng.
  - **Khó**: Tăng độ khó sau mỗi **150 điểm**, ngay từ đầu đã có khối lớn và hình phức tạp.
- **Đảm bảo lượt khối hợp lệ**: Mỗi lần phát 3 khối mới luôn đảm bảo có ít nhất **1 khối đặt được** nếu bảng còn chỗ cho khối 1 ô.
- **Lưu kỷ lục theo từng chế độ**: Điểm cao nhất được lưu riêng biệt cho từng chế độ (**Dễ**, **Trung bình**, **Khó**) bằng `SharedPreferences`.

### Hệ thống tính điểm & lưu kỷ lục
- **Đặt khối**: Cộng **1 điểm** cho mỗi ô đặt xuống lưới.
- **Xóa hàng/cột**: Mỗi hàng/cột xóa được **10 điểm**, nhân với tổng số hàng/cột xóa cùng lúc (`10 × N × N`, ví dụ xóa 1 hàng = 10 điểm, xóa cùng lúc 2 hàng/cột = 40 điểm, 3 hàng/cột = 90 điểm).
- **Combo liên tiếp**: Các lượt đặt nối tiếp nhau đều có xóa hàng/cột sẽ được thưởng thêm **5 × số combo** (lượt xóa thứ 2 liên tiếp = Combo ×1 `+5`, lượt thứ 3 = Combo ×2 `+10`, ...). Nếu một lượt đặt không xóa hàng/cột nào, chuỗi combo sẽ đặt lại về 0.
- **Lưu điểm cao nhất**: Lưu ngoại tuyến bằng `SharedPreferences` của Android, giữ nguyên kỷ lục ngay cả khi đóng hoàn toàn ứng dụng.

### Trải nghiệm giao diện
- **Kéo thả trực quan**: Khi chạm và kéo, khối được nâng lên phía trên đầu ngón tay để không bị che khuất, đồng thời hiển thị **bóng xem trước vị trí đặt** và làm sáng các hàng/cột sắp được xóa.
- **Hiệu ứng xóa hàng**: Các ô thuộc hàng/cột đầy sẽ phát sáng nhẹ và mờ dần trước khi biến mất.
- **Hộp thoại tiện ích**: Hộp thoại kết thúc ván chơi (với biểu tượng mochi dễ thương, điểm đạt được, điểm cao nhất, huy hiệu kỷ lục mới và nút **Chơi lại**), hộp thoại xác nhận chơi mới và hộp thoại hướng dẫn luật chơi tiếng Việt.

---

## Cấu trúc mã nguồn

Logic trò chơi được tách biệt hoàn toàn khỏi giao diện Jetpack Compose theo kiến trúc **MVVM**:

- `app/src/main/java/com/example/game/model/`
  - `GameModels.kt`: Các mô hình dữ liệu trạng thái lưới, 4 màu khối mochi pastel, combo, xem trước và trạng thái UI (`GameUiState`).
  - `BlockShapes.kt`: Danh sách đầy đủ các hình khối và bộ sinh khối ngẫu nhiên cân bằng.
- `app/src/main/java/com/example/game/logic/`
  - `GameEngine.kt`: Bộ máy luật chơi thuần Kotlin (kiểm tra hợp lệ, đặt khối, xóa nhiều hàng/cột, tính điểm và combo, kiểm tra hết nước đi).
- `app/src/main/java/com/example/data/`
  - `HighScoreRepository.kt`: Lưu và đọc điểm cao nhất bền vững bằng `SharedPreferences`.
- `app/src/main/java/com/example/game/`
  - `GameViewModel.kt`: Quản lý luồng trạng thái `StateFlow<GameUiState>`, điều phối hiệu ứng xóa hàng và lưu kỷ lục.
- `app/src/main/java/com/example/ui/`
  - `ModeSelectionScreen.kt`: Màn hình chọn 3 chế độ (Dễ, Trung bình, Khó) kèm kỷ lục riêng của từng chế độ.
  - `GameScreen.kt`: Màn hình chính màn hình dọc gọn gàng với nhãn ngắn gồm thanh tiêu đề, nút quay lại chọn chế độ, nhãn chế độ đang chơi, giao diện chúc mừng vượt mốc mochi, thẻ điểm hiện tại & điểm cao nhất, lưới 8×8, khay 3 khối và lớp phủ kéo thả.
  - `components/GameBoardCanvas.kt`: Vẽ lưới 8×8 nền tối, bóng xem trước và hiệu ứng mờ dần khi xóa.
  - `components/BlockTray.kt`: Khay 3 khối chờ và khối nổi phía trên ngón tay khi kéo.
  - `components/MochiVisuals.kt`: Nền tối pastel, khối mochi bo tròn mềm, hiệu ứng pháo giấy pastel và bộ icon đồng bộ (mặt cười mochi, ngôi sao điểm, vương miện kỷ lục, mochi hộp thoại thua và mũi tên chơi lại).
  - `components/GameDialogs.kt`: Giao diện chúc mừng mốc điểm mochi, hộp thoại thua, xác nhận chơi lại/đổi chế độ và hướng dẫn chi tiết trong nút `?`.
  - `theme/`: Bộ màu sắc nền tối tím than kết hợp pastel độ tương phản cao, kiểu chữ tiếng Việt (`Be Vietnam Pro`, `Quicksand`) và giao diện Material 3.

---

## Biên dịch và chạy ứng dụng

1. Mở thư mục dự án bằng **Android Studio**.
2. Chờ Gradle đồng bộ dự án (không cần cấu hình API key hay thư viện mạng).
3. Chọn thiết bị Android hoặc máy ảo (minSdk 24+) và nhấn **Run** (`./gradlew assembleDebug`).

---

## Tác giả

- **Họ tên:** Nguyễn Minh Hạnh
- **MSSV:** K235480106023
- **Lớp:** 59KTP
