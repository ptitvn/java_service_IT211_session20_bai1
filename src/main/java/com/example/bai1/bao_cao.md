## Phân tích Access Token vs Refresh Token

**Access Token**: thời gian sống ngắn (15 phút), mang payload roles/claims,
dùng để gọi API nghiệp vụ. Lưu phía Client trong memory (biến JS), KHÔNG
lưu localStorage để tránh XSS. Rủi ro lộ: kẻ tấn công dùng được tối đa
15 phút — hệ thống xử lý bằng cờ `revoked=true` trong bảng Token,
buộc filter từ chối ngay cả khi chữ ký JWT còn hợp lệ.

**Refresh Token**: thời gian sống dài (7 ngày), chỉ dùng để xin Access Token
mới. Lưu phía Client trong HttpOnly Cookie để chống XSS. Rủi ro lộ: nguy
hiểm hơn vì tồn tại lâu — hệ thống xử lý bằng cơ chế thu hồi: khi phát
hiện bất thường, đặt `revoked=true` và `expired=true` là token vô hiệu
ngay lập tức, không cần chờ hết hạn tự nhiên.

**Thiết kế DB với cờ revoked**: giải quyết giới hạn cốt lõi của JWT stateless
— JWT không thể thu hồi giữa chừng. Bằng cách truy vấn DB ở mỗi request,
hệ thống đạt được khả năng forced logout tức thời và audit log đầy đủ
(không xóa cứng dữ liệu).