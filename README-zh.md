# Sparrow

轻量级全栈项目，基于 Spring Boot + React + Tauri，可打包为独立的 Windows 桌面应用程序。

## 功能特性

- 亮色 / 暗色模式
- 完整多语言支持（中文、英文）
- 用户登录注册
- 基于角色的权限控制
- 可配置的系统设置
- API Key 认证
- 基础 CRUD 操作（用户管理）
- 邮箱验证码找回密码
- APK 渠道包批量构建

## 数据目录

应用运行后，所有数据存储在用户个人目录下：

```
C:\Users\<你的用户名>\.sparrow\
├── data\
│   └── sparrow.db          # SQLite 数据库（用户、项目、渠道等数据）
├── apks\                   # 打包生成的 APK 文件
└── temp\                   # 临时构建文件
```

## 技术栈

| 分类 | 技术 |
|------|------|
| 后端 | Java 17, Spring Boot 3.5, sa-token, mybatis-plus |
| 前端 | React 19, Vite 7, Mantine UI |
| 数据库 | SQLite（嵌入式，无需安装） |
| 桌面 | Tauri 2.x (Rust), NSIS 安装包 |

## 快速开始

### Windows 桌面应用

详见 [桌面应用构建指南](DESKTOP_BUILD_GUIDE.md)

### JAR 直接运行

```bash
cd backend
mvn clean package -DskipTests
java -jar target/sparrow-*.jar
```

浏览器访问 `http://localhost:8080`

## 默认登录

- 用户名：`root`
- 密码：`Root@123.`

## License

MIT License
