# Sparrow

<div align="center">
  <img src="frontend/public/sparrow.svg" alt="sparrow" width="120" />
</div>

[![English README](https://img.shields.io/badge/README-English-blue?style=flat-square)](README-en.md)

轻量级全栈项目，基于 Spring Boot + React + Tauri，可打包为独立的 Windows 桌面应用程序。

安卓 app  参数注入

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

## 技术栈

### 后端
- Java 17
- Spring Boot 3.5.3
- sa-token 1.44.0
- mybatis-plus 3.5.12
- SQLite 嵌入式数据库

### 前端
- React 19
- Vite 7
- Mantine UI 8
- Mantine DataTable 8
- tabler icons 3

### 桌面应用
- Tauri 2.x（Rust）
- NSIS 安装包

## 数据目录

应用运行后，所有数据存储在用户个人目录下：

```
C:\Users\<你的用户名>\.sparrow\
├── data\
│   └── sparrow.db          # SQLite 数据库（用户、项目、渠道等数据）
├── apks\                   # 打包生成的 APK 文件
└── temp\                   # 临时构建文件
```

> 备份数据时只需复制 `.sparrow` 整个目录即可。

## 部署方式

### 方式一：Windows 桌面应用（推荐）

打包为独立的 `.exe` 安装包，双击安装，无需额外依赖。

详见 [桌面应用构建指南](DESKTOP_BUILD_GUIDE.md)

### 方式二：JAR 直接运行

```bash
cd backend
mvn clean package -DskipTests
java -jar target/sparrow-*.jar
```

浏览器访问 `http://localhost:8080`

### 方式三：Docker

详见 [documents/deployment/](documents/deployment/) 目录。

## 开发

### 项目结构

```
sparrow/
├── backend/                  # 后端（Spring Boot）
│   ├── pom.xml               # Maven 配置
│   └── src/
│       └── main/
│           ├── java/         # Java 源码
│           └── resources/
│               ├── application.yml   # 应用配置
│               ├── schema.sql        # 数据库建表脚本
│               └── static/           # 前端静态资源（构建后放入）
├── frontend/                 # 前端（React + Vite）
│   ├── package.json          # NPM 配置
│   ├── vite.config.js        # Vite 配置
│   ├── public/               # 静态资源
│   └── src/                  # React 源码
├── src-tauri/                # Tauri 桌面应用
│   ├── Cargo.toml            # Rust 依赖
│   ├── tauri.conf.json       # Tauri 配置
│   ├── src/                  # Rust 源码
│   ├── icons/                # 应用图标
│   └── resources/            # 打包资源（含后端 JAR）
└── documents/                # 文档
    └── deployment/           # 部署脚本
```

### 启动后端

```bash
cd backend
mvn spring-boot:run
```

### 启动前端开发服务器

```bash
cd frontend
npm install
npm run dev
```

前端开发服务器运行在 `http://localhost:3000`，会自动代理 `/api` 到后端 `http://localhost:8080`。

### 打包 JAR

```bash
# 1. 构建前端
cd frontend
npm run build

# 2. 复制到后端
cd ..
cp -r frontend/dist backend/src/main/resources/static

# 3. 构建 JAR
cd backend
mvn clean package -DskipTests
```

### 打包 Windows 桌面应用

详见 [DESKTOP_BUILD_GUIDE.md](DESKTOP_BUILD_GUIDE.md)

## 数据库配置

项目默认使用 SQLite 嵌入式数据库，无需安装任何数据库服务。

如需改为其他数据库（如 MySQL），修改 `backend/src/main/resources/application.yml` 中的配置：

```yaml
# SQLite（默认）
spring:
  datasource:
    url: jdbc:sqlite:${user.home}/.sparrow/data/sparrow.db
    driver-class-name: org.sqlite.JDBC

# MySQL（如需切换）
# spring:
#   datasource:
#     url: jdbc:mysql://localhost:3306/sparrow?useUnicode=true&characterEncoding=UTF-8
#     username: root
#     password: your_password
#     driver-class-name: com.mysql.cj.jdbc.Driver
```

## 默认登录

- 用户名：`root`
- 密码：`Root@123.`

## License

MIT License
