Các bạn tải project về máy và giải nén vào thư mục bất kỳ. Project dùng Java 26. Để đóng gói bản phát hành, hãy dùng JDK có bản vá bảo mật mới nhất, ưu tiên JDK 27 tích hợp JavaFX.

Sau khi giải nén:

Mở IDE (IntelliJ IDEA hoặc IDE Java mà các bạn đang sử dụng).
Chọn File → Open.
Chọn thư mục project vừa giải nén.
Chờ IDE tải và cấu hình các dependency cần thiết.
Tìm class App, sau đó chọn Run để khởi động chương trình.

Nếu project chưa chạy được, hãy kiểm tra Project SDK và dùng JDK 26 trở lên.

### Build bằng Maven

Đặt `JAVA_HOME` trỏ tới JDK đã chọn. Chạy các lệnh sau trong thư mục có `pom.xml`.

```shell
mvn -version
mvn clean verify
```

Kiểm tra dòng `Java version` trong kết quả lệnh đầu tiên. Lệnh thứ hai biên dịch project và tạo file `target/PatterrnsDemo-4.0.0.jar`.

Với JDK thông thường, Maven tải JavaFX từ Maven Central. Nếu Windows báo `cannot read file ...javafx-...-win.jar` trong thư mục cache bị giới hạn quyền, hãy trỏ `JAVA_HOME` tới bản JDK 26 hoặc 27 đã tích hợp JavaFX, chẳng hạn Zulu JDK FX. Maven sẽ dùng các module JavaFX của JDK đó. Có thể kiểm tra chúng bằng `java --list-modules` và tìm `javafx.controls` cùng `javafx.fxml`.

Với JDK đã tích hợp JavaFX, có thể mở trực tiếp JAR vừa build.

```shell
java --enable-native-access=javafx.graphics --module-path target/PatterrnsDemo-4.0.0.jar -m vn.edu.patterrnsdemo/vn.edu.patterrnsdemo.App
```

### Sơ đồ UML và mẫu yêu thích

Chọn một pattern và mở tab **UML** hoặc nhấn **Ctrl+U**. Có thể kéo để di chuyển sơ đồ, chỉnh mức zoom, bấm **Vừa khung**, hoặc **Xuất .puml** để lưu mã PlantUML. Tab **Vai trò** vẫn hiển thị luồng xử lý của ví dụ.

Bấm **Lưu mẫu** để đánh dấu pattern. Nút **★** ở đầu danh mục bật bộ lọc yêu thích, có thể kết hợp với ô tìm kiếm và bộ lọc nhóm. Các mẫu đã lưu được giữ lại khi mở lại ứng dụng.

### Bản phát hành có chữ ký

Trước khi mở một JAR tải về, dùng trình khởi chạy đã xác minh và dấu vân tay chứng thư lấy từ kênh tin cậy. [Hướng dẫn ký, xác minh và mở JAR](packaging/SIGNED-RELEASE.md)

Chúc các bạn sử dụng project thuận lợi. Thank you! ^^

Bản `.exe` trước đây được lưu trên [Google Drive](https://drive.google.com/drive/u/3/folders/1bY2yHmf9DvbeMkTzXILGcpWZbpST1QqT).

Trương Hoàng Vũ 2026.
