# LoginMod — Forge 1.19.2

Mod đăng nhập kiểu AuthMe cho Minecraft server 1.19.2 (Forge).

## Tính năng
- Khi join server: player bị **freeze** (không chat, không interact, không nhận damage, không chết)
- Lần đầu: dùng `/register <mật_khẩu> <xác_nhận>` để tạo tài khoản
- Lần sau: dùng `/login <mật_khẩu>` để đăng nhập
- Mật khẩu được hash bằng **SHA-256** và lưu vào `loginmod/passwords.txt`
- Sau khi đăng nhập thành công → chơi bình thường

## Lệnh

| Lệnh | Mô tả |
|------|-------|
| `/register <pass> <pass>` | Đăng ký tài khoản (tối thiểu 6 ký tự) |
| `/login <pass>` | Đăng nhập |

## Cách Build

### Yêu cầu
- Java 17+
- Gradle 7+

### Các bước

```bash
# 1. Clone / copy project này vào máy
# 2. Chạy lệnh build
./gradlew build

# File .jar sẽ nằm ở:
# build/libs/loginmod-1.0.0.jar
```

### Cài vào server
1. Chép `loginmod-1.0.0.jar` vào thư mục `mods/` của Forge server
2. Khởi động server
3. File dữ liệu sẽ tự tạo tại `loginmod/passwords.txt`

## Cấu trúc File

```
loginmod/
├── build.gradle
├── settings.gradle
└── src/main/java/com/loginmod/
    ├── LoginMod.java               # Main class
    ├── commands/
    │   ├── LoginCommand.java       # /login
    │   └── RegisterCommand.java    # /register
    ├── data/
    │   └── PlayerDataManager.java  # Lưu/đọc mật khẩu, quản lý auth state
    └── events/
        └── LoginEventHandler.java  # Chặn action khi chưa login
```

## Lưu ý
- Mod chỉ chạy **server-side** (không cần cài phía client)
- Mật khẩu tối thiểu **6 ký tự**
- Mỗi lần player rời server → trạng thái login **reset**, phải login lại khi join
