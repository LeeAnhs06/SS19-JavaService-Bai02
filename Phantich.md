Đoạn code cũ có 2 lỗi bảo mật chính:

1. Hardcode Secret Key
private static final String HARDCODED_SECRET_KEY = "ThisIsAVerySecretKeyButItsHardcodedAndTooShort";

Lỗi này nguy hiểm vì secret key nằm trực tiếp trong source code. Nếu kẻ tấn công đọc được mã nguồn, log, file build hoặc repository Git, họ có thể lấy secret key.

Khi có secret key, attacker có thể tự tạo JWT giả mạo, ví dụ token có subject là admin. Vì token được ký bằng đúng secret key, hệ thống sẽ tưởng token đó là hợp lệ.

2. Access Token sống quá lâu
private static final long ACCESS_TOKEN_EXPIRATION_DAYS = 30;

Access Token sống 30 ngày là quá dài. Nếu token bị đánh cắp, attacker có thể dùng token đó trong suốt 30 ngày để truy cập hệ thống.

Với hệ thống chứng khoán, hậu quả có thể rất nghiêm trọng:

- Mạo danh người dùng.
- Xem thông tin tài khoản.
- Thực hiện lệnh giao dịch trái phép.
- Mạo danh ADMIN.
- Gây thất thoát tài sản hoặc lộ dữ liệu nhạy cảm.