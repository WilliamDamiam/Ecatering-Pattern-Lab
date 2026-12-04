# Ký và kiểm tra bản phát hành

Chạy lệnh trong thư mục gốc của repo bằng JDK đã cập nhật bản vá. Lệnh `launch` dùng các module JavaFX tích hợp trong JDK. Giữ bản tin cậy của `packaging/VerifiedRelease.java` và dấu vân tay chứng chỉ riêng với tệp JAR cần kiểm tra.

## Người phát hành

Tạo JAR bằng Maven, sau đó dùng khóa ký mã của bạn. `jarsigner` sẽ hỏi mật khẩu kho khóa. Các giá trị trong ngoặc nhọn cần được thay bằng thông tin của bản phát hành.

```text
mvn clean verify
jarsigner -keystore "<duong-dan-toi-kho-khoa>" -digestalg SHA-256 -signedjar ECateringPatternLab-signed.jar target/PatterrnsDemo-4.0.0.jar <alias>
keytool -list -v -keystore "<duong-dan-toi-kho-khoa>" -alias <alias>
```

Công bố dấu vân tay **SHA-256 của chứng chỉ người ký** qua một kênh được xác thực độc lập với chỗ tải JAR. Giữ khóa riêng và kho khóa ngoài repo. Dùng một chữ ký cho mỗi JAR và ký lại bản phân phối khi xoay khóa hoặc gia hạn chứng chỉ.

Nếu bạn chưa có khóa riêng và kiểm soát kênh phân phối dấu vân tay, có thể tạo chứng chỉ tự ký dành cho việc ký mã.

```text
keytool -genkeypair -alias ecatering-release -keyalg EC -groupname secp256r1 -dname "CN=E-Catering Pattern Lab Release" -ext KU=digitalSignature -ext EKU=codeSigning -validity 365 -storetype PKCS12 -keystore "<duong-dan-toi-kho-khoa>"
```

## Người cài đặt

Thay `<SHA-256>` bằng dấu vân tay đã xác nhận qua kênh tin cậy, có thể viết liền hoặc dùng dấu hai chấm giữa các byte. Lệnh thứ nhất chỉ kiểm tra. Lệnh thứ hai kiểm tra bản sao tạm rồi mới mở ứng dụng.

```text
java packaging/VerifiedRelease.java verify ECateringPatternLab-signed.jar <SHA-256>
java packaging/VerifiedRelease.java launch ECateringPatternLab-signed.jar <SHA-256>
```

Trình kiểm tra yêu cầu chữ ký JDK hợp lệ trên toàn bộ manifest và từng tệp, với đúng chứng chỉ đã ghim. Nó từ chối JAR thiếu hoặc thừa tệp, có tên mục trùng, bị sửa sau khi ký, được ký bằng chứng chỉ khác hoặc có chứng chỉ hết hạn. Chi tiết về chữ ký JAR có trong tài liệu JDK. [jarsigner](https://docs.oracle.com/en/java/javase/26/docs/specs/man/jarsigner.html)

Tính toàn vẹn ở đây dựa trên hệ điều hành, JDK, trình kiểm tra và dấu vân tay mà bạn tin cậy. Người có quyền sửa môi trường đó hoặc lấy được khóa ký có thể vượt qua lớp kiểm tra này. Cơ chế này xác thực nguồn và nội dung của JAR, còn việc đánh giá hành vi của bản phát hành vẫn thuộc về quy trình xây dựng và kiểm thử.
