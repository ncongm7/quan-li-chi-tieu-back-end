# Giai đoạn 1: Build ứng dụng với Maven
# Sử dụng một image có sẵn cả Maven và Java (chọn Java 17, bạn có thể thay đổi nếu cần)
FROM maven:3.8.5-openjdk-17 AS build

# Tạo một thư mục làm việc bên trong image
WORKDIR /app

# Copy toàn bộ source code của bạn vào thư mục làm việc
COPY . .

# Chạy lệnh Maven để build ra file .jar, bỏ qua test
RUN mvn clean package -DskipTests

# Giai đoạn 2: Chạy ứng dụng
# Sử dụng một image Java nhẹ hơn, chỉ cần để chạy (không cần Maven nữa)
FROM openjdk:17-jdk-slim

# Tạo thư mục làm việc
WORKDIR /app

# Copy file .jar đã được build từ giai đoạn 'build' vào image hiện tại
# và đổi tên nó thành app.jar cho dễ gọi
COPY --from=build /app/target/*.jar app.jar

# Lệnh để chạy ứng dụng khi container khởi động
# Ứng dụng sẽ chạy trên port được định nghĩa bởi biến môi trường PORT
CMD ["java", "-jar", "app.jar"]