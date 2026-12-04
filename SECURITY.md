# Bảo mật E-Catering Pattern Lab

## Bản phát hành đã xác minh

Dùng trình khởi chạy dành cho bản JAR đã ký. Công cụ này dùng dấu vân tay SHA-256 của chứng thư phát hành để xác minh chữ ký, nội dung và tài nguyên trước khi mở ứng dụng. Nhận dấu vân tay qua một kênh tin cậy độc lập với tệp tải xuống. Người phát hành giữ khóa riêng trong kho khóa có bảo vệ và cung cấp chứng thư hoặc dấu vân tay qua kênh đó. [Hướng dẫn phát hành](packaging/SIGNED-RELEASE.md)

Kiểm tra chữ ký giúp phát hiện JAR bị thay đổi, gắn thêm nội dung hoặc ký bằng chứng thư khác. Mức bảo vệ phụ thuộc vào JDK, trình xác minh, dấu vân tay và máy đang chạy chúng. Nếu máy đã bị chiếm quyền, cần xác minh bản tải trên một máy đáng tin.

## Dữ liệu cục bộ

Ứng dụng mở các màn hình FXML đóng gói sẵn trong module. Danh sách yêu thích chỉ đọc tệp đánh dấu khớp với mẫu trong danh mục và từ chối thư mục chuyển hướng trong vùng lưu của app. Khi xuất PlantUML, app tạo tệp tạm trong thư mục đích rồi thay thế tệp `.puml` đã chọn. App từ chối tệp đích và thư mục chứa trực tiếp nếu chúng là liên kết hoặc điểm chuyển hướng.

## Công cụ build

Dùng JDK có bản vá hiện hành cho bản phát hành. Maven yêu cầu kiểm tra checksum khi tải dependency và bỏ qua kho tải do dependency bắc cầu khai báo. Dependabot theo dõi các bản cập nhật Maven hằng tuần.

## Báo lỗi

Khi gửi lỗi bảo mật cho chủ dự án, hãy gửi riêng phiên bản app, phiên bản JDK, hệ điều hành và mô tả ngắn về tác động. Hãy bỏ thông tin tài khoản, đường dẫn cá nhân, khóa và dữ liệu riêng khỏi tệp đính kèm.
