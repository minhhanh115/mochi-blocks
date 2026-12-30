# Nhật ký thực hiện: Mochi Blocks

- **Họ tên:** Nguyễn Minh Hạnh
- **MSSV:** K235480106023
- **Lớp:** 59KMT
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android), mã TEE0419

## 1. Ý tưởng và yêu cầu

Mochi Blocks là trò chơi giải đố xếp khối trên bảng 8×8, mỗi khối được thiết kế như một chiếc bánh mochi pastel dễ thương.

### 1.1. Yêu cầu về giao diện

- Toàn bộ bằng tiếng Việt, tối ưu cho màn hình dọc.
- Nền tối tím than dịu mắt, chữ màu kem tương phản cao.
- Khối mochi bo tròn với 4 màu: hồng phấn, xanh bạc hà, tím lavender, vàng bơ.
- Biểu tượng ứng dụng là khối mochi hồng mặt cười.

### 1.2. Luật chơi

- Bảng chơi 8×8, mỗi lượt có 3 khối ngẫu nhiên.
- Các hình khối: 1 ô, thanh 2 đến 5 ô, vuông 2×2 và 3×3, chữ L, chữ T, chữ Z. Khối không xoay được.
- Đặt hết 3 khối thì nhận 3 khối mới.
- Hàng ngang hoặc cột dọc đủ 8 ô sẽ bị xóa; có thể xóa nhiều hàng, cột cùng lúc.
- Ván kết thúc khi không còn chỗ đặt bất kỳ khối nào còn lại.

### 1.3. Cách tính điểm

| Hành động | Điểm |
|---|---|
| Đặt khối | 1 điểm mỗi ô |
| Xóa N hàng/cột cùng lúc | 10 × N × N |
| Xóa ở nhiều lượt liên tiếp (combo) | Thưởng thêm 5 × số combo |

### 1.4. Chế độ chơi

| Chế độ | Tăng độ khó sau mỗi | Đặc điểm |
|---|---|---|
| Dễ | 500 điểm | Ban đầu chủ yếu là khối nhỏ |
| Trung bình | 300 điểm | Nhịp chơi cân bằng |
| Khó | 150 điểm | Có khối lớn và phức tạp ngay từ đầu |

### 1.5. Yêu cầu kỹ thuật

- Viết bằng Kotlin và Jetpack Compose, theo kiến trúc MVVM.
- Chơi ngoại tuyến, điểm cao nhất lưu bằng `SharedPreferences`.
- Hỗ trợ Android 7.0 (API 24) trở lên.

## 2. Xây dựng prompt

Công cụ dùng để xây dựng prompt: **Claude** (mô hình Sonnet 5.6), trong cuộc trò chuyện "Chọn game làm app". Prompt được chia thành các phần rõ ràng: yêu cầu chung, luật chơi, cách tính điểm và giao diện.

<img src="image/Xây%20dựng%20prompt%20với%20Claude.png" alt="Xây dựng prompt với Claude" width="700">

### 2.1. Nội dung prompt ban đầu

```text
Tạo ứng dụng game Android bằng Kotlin + Jetpack Compose, tên "Xếp Khối Sen".
Chạy offline, màn hình dọc, biên dịch được bằng Android Studio,
không dùng thư viện ngoài không cần thiết, không cần API key.

LUẬT CHƠI
- Lưới 8x8.
- Mỗi lượt có 3 khối ngẫu nhiên (1 ô, thanh 2-5 ô, vuông 2x2 và 3x3,
  chữ L, chữ T, chữ Z). Khối không xoay được.
- Kéo thả khối vào lưới. Chỉ đặt được khi mọi ô đều trống và nằm trong lưới.
- Đặt đủ 3 khối thì phát 3 khối mới.
- Hàng hoặc cột đầy thì bị xóa, có thể xóa nhiều hàng/cột cùng lúc.
- Hết chỗ đặt cho tất cả khối còn lại thì thua.

ĐIỂM
- Mỗi ô đặt xuống: 1 điểm.
- Mỗi hàng/cột xóa: 10 điểm, nhân với số hàng/cột xóa cùng lúc.
- Combo: các lượt đặt liên tiếp đều có xóa thì cộng thêm 5 x số combo.
- Lưu điểm cao nhất, giữ lại khi tắt app.

GIAO DIỆN
- Phong cách hồ sen: nền xanh đậm, khối màu hồng, vàng, xanh ngọc, bo góc.
- Trên cùng: điểm hiện tại và điểm cao nhất. Giữa: lưới. Dưới: 3 khối chờ.
- Khi kéo, khối hiện phía trên ngón tay và có bóng xem trước vị trí đặt.
- Hiệu ứng mờ dần khi xóa hàng.
- Hộp thoại thua có điểm và nút "Chơi lại".
- Toàn bộ chữ bằng tiếng Việt.

MÃ NGUỒN
- Tách logic game (ViewModel) khỏi giao diện.
- Viết README.md giới thiệu tên app, ý tưởng, chức năng chính và tác giả:
  Họ tên: Nguyễn Minh Hạnh , MSSV: K235480106023, Lớp: 59KMT.
```


### 2.2. Các điều chỉnh sau prompt ban đầu

| Nội dung | Prompt ban đầu | Sản phẩm cuối |
|---|---|---|
| Tên ứng dụng | Xếp Khối Sen | Mochi Blocks |
| Phong cách | Hồ sen, nền xanh đậm | Khối mochi pastel, nền tối tím than |
| Màu khối | Hồng, vàng, xanh ngọc | Hồng phấn, xanh bạc hà, tím lavender, vàng bơ |
| Chế độ chơi | Chưa yêu cầu | Dễ, Trung bình, Khó |
| Vượt mốc điểm | Chưa yêu cầu | Tăng độ khó và hiện chúc mừng |

## 3. Sinh mã nguồn bằng Google AI Studio

Đưa prompt đã xây dựng vào Google AI Studio để sinh mã nguồn và file README.md, sau đó xem thử trên khung Preview. Ở bước trong ảnh, AI Studio đã đổi tên ứng dụng thành Mochi Blocks, thiết kế lại giao diện theo phong cách mochi và cập nhật thông tin tác giả trong README.

<img src="image/Sinh%20mã%20nguồn%20bằng%20Google%20AI%20Studio.png" alt="Sinh mã nguồn bằng Google AI Studio" width="700">

## 4. Push mã nguồn lên GitHub

Trong AI Studio, mở tab **GitHub**, liên kết với repo `minhhanh115/mochi-blocks` (nhánh `main`) rồi bấm **Push changes to GitHub**.

Các bước thực hiện:

1. Mở tab **GitHub** trong AI Studio và chọn tài khoản `minhhanh115`.
2. Liên kết với repo `mochi-blocks`, nhánh `main`.
3. Kiểm tra danh sách file thay đổi (56 file).
4. Bấm **Push changes to GitHub**.

<img src="image/Push%20changes%20to%20GitHub.png" alt="Push mã nguồn từ AI Studio lên GitHub" width="700">

Sau khi push, mã nguồn đã xuất hiện trên GitHub. Lúc chụp ảnh, repo còn ở chế độ Private; repo cần để Public khi nộp bài.

<img src="image/Sau%20khi%20Push.png" alt="Repo GitHub sau khi push" width="700">

## 5. Biên dịch bằng Android Studio

Trong Android Studio, chọn **Clone Repository** để tải mã nguồn từ GitHub về máy.

Phiên bản sử dụng: Android Studio Rabbit 3 (2026.2.3 Patch 1).

1. Ở màn hình Welcome, chọn **Clone Repository**.
2. Nhập đường dẫn repo, dự án được lưu vào `StudioProjects\mochi-blocks`.
3. Chờ tải mã nguồn và đồng bộ Gradle.

<img src="image/Pull%20(clone)%20mã%20nguồn%20từ%20GitHub%20về%20Android%20Studio.png" alt="Clone mã nguồn về Android Studio" width="700">

Sau khi Gradle đồng bộ, biên dịch bản debug. Kết quả là **BUILD SUCCESSFUL**. Điện thoại Samsung SM-A576B và máy ảo Pixel 8 đều đã được Android Studio nhận.

<img src="image/Kết%20nối%20và%20chạy%20thử%20trên%20Android.png" alt="Build thành công và kết nối thiết bị" width="700">

### Chỉnh sửa cấu hình build

Trong file `app/build.gradle.kts`, dòng `signingConfig = signingConfigs.getByName("debugConfig")` ở phần `debug` đã được xóa (commit `demo1`). Cấu hình này cần file `debug.keystore`, file không có trong repo; sau khi xóa, bản debug dùng khóa mặc định của Android Studio.

## 6. Chạy thử trên điện thoại thật

Ứng dụng được chạy trên điện thoại Samsung SM-A576B (Android 17).

### Biểu tượng ứng dụng

<img src="image/Icon%20app.jpg" alt="Biểu tượng Mochi Blocks trên điện thoại" width="300">

### Chọn chế độ chơi

Có 3 chế độ, mỗi chế độ lưu kỷ lục riêng. Mốc tăng độ khó: Dễ 500 điểm, Trung bình 300 điểm, Khó 150 điểm.

<img src="image/Lựa%20chọn%20cấp%20độ.jpg" alt="Màn hình chọn chế độ" width="300">

### Hướng dẫn chơi

Nút **?** mở hướng dẫn về luật chơi, cách tính điểm và các chế độ.

<img src="image/Hướng%20dẫn%20chi%20tiết.jpg" alt="Hộp thoại hướng dẫn" width="300">

### Màn hình chơi

Kéo khối từ khay bên dưới và thả vào lưới 8×8. Phía trên hiển thị điểm hiện tại và điểm cao nhất.

<img src="image/Giao%20diện%20khi%20chơi.jpg" alt="Màn hình chơi" width="300">

### Vượt mốc điểm

Khi vượt mốc, ứng dụng hiện lời chúc mừng và tăng cấp độ. Ảnh chụp ở mốc 1000 điểm, chế độ Dễ, cấp 3.

<img src="image/Vượt%20mốc%20.jpg" alt="Chúc mừng vượt mốc" width="300">

### Đổi chế độ

Khi bấm nút quay lại giữa ván, ứng dụng hỏi xác nhận để tránh thoát nhầm.

<img src="image/Đổi%20chế%20độ.jpg" alt="Xác nhận đổi chế độ" width="300">

### Kết thúc ván

Khi không còn chỗ đặt khối, ứng dụng hiện điểm, kỷ lục, nút **Chơi lại** và **Chọn chế độ**.

<img src="image/Hết%20nước%20đi.jpg" alt="Hộp thoại hết nước đi" width="300">

## 7. Quá trình phát triển qua các commit

| Thời gian | Commit | Nội dung |
|---|---|---|
| 30/12/2026 22:10 | `Initial commit` | Tạo repo và file README |
| 30/12/2026 22:15 | `feat(theme)` | Đưa mã nguồn lên: giao diện mochi pastel, logic trò chơi, tài nguyên |
| 31/12/2026 00:07 | `demo1` | Sửa cấu hình ký bản debug |
| 31/12/2026 00:42 | `feat(game)` | Thêm 3 chế độ khó và màn chúc mừng vượt mốc |

## 8. Cấu trúc mã nguồn chính

| File | Vai trò |
|---|---|
| `GameEngine.kt` | Luật chơi: kiểm tra vị trí, đặt khối, xóa hàng/cột, tính điểm |
| `BlockShapes.kt` | Các hình khối và cách sinh khối ngẫu nhiên |
| `GameModels.kt` | Dữ liệu trạng thái trò chơi |
| `GameViewModel.kt` | Điều phối trạng thái và hiệu ứng |
| `HighScoreRepository.kt` | Lưu và đọc điểm cao nhất |
| `ModeSelectionScreen.kt` | Màn hình chọn chế độ |
| `GameScreen.kt` | Màn hình chơi |
| `GameBoardCanvas.kt`, `BlockTray.kt` | Vẽ bảng chơi và khay khối |
| `GameDialogs.kt`, `MochiVisuals.kt` | Hộp thoại và hình ảnh mochi |

## 9. Kết quả

Ứng dụng đã biên dịch được bằng Android Studio và chạy trên điện thoại Android thật, với các chức năng đã minh họa ở trên.

| Nội dung kiểm tra trên điện thoại | Kết quả trong ảnh |
|---|---|
| Mở màn hình chọn chế độ | Hiển thị đủ 3 chế độ và kỷ lục riêng |
| Chơi và tính điểm | Điểm cập nhật, kỷ lục chế độ Dễ đạt 1129 |
| Vượt mốc điểm | Hiện chúc mừng ở mốc 1000, lên cấp 3 |
| Hết nước đi | Hiện hộp thoại tổng kết và nút chơi lại |
| Đổi chế độ giữa ván | Hiện hộp thoại xác nhận |
