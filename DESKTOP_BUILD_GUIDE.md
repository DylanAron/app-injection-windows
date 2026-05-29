# Sparrow Windows 桌面应用构建指南

## 概述

Sparrow 已从依赖 MySQL + MinIO 的 Web 应用改造为 **完全独立的 Windows 桌面应用**：

| 原来 | 现在 |
|------|------|
| MySQL 数据库 | SQLite 嵌入式数据库 |
| MinIO 对象存储 | 本地文件存储 |
| 浏览器访问 | Tauri 桌面窗口 |
| 需要安装 Java | **内置精简版 JRE（用户无需安装 Java）** |

## 数据目录

应用运行后，所有数据存储在：

```
C:\Users\<你的用户名>\.sparrow\
├── data\
│   └── sparrow.db          # SQLite 数据库文件
├── apks\                   # 生成的 APK 文件
├── temp\                   # 临时构建文件
└── backend.log             # 后端运行日志（排查问题时查看）
```

如需迁移数据或重装后恢复，只需复制整个 `.sparrow` 目录即可。

## 环境准备

需要安装以下工具（仅构建时需要，最终用户无需安装）：

| 工具 | 说明 | 下载地址 |
|------|------|---------|
| Java 17+ JDK | 后端运行环境，构建时用于 jlink 生成精简 JRE | https://adoptium.net/temurin/releases/?version=17 |
| Apache Maven | Java 构建工具 | https://maven.apache.org/download.cgi |
| Node.js 18+ | 前端构建工具 | https://nodejs.org/ |
| Rust | Tauri 编译环境 | winget install Rustlang.Rustup |
| Visual Studio C++ 构建工具 | Windows 打包必需 | https://visualstudio.microsoft.com/visual-cpp-build-tools/ |

**Visual Studio C++ 构建工具安装说明：**
- 勾选 **"使用 C++ 的桌面开发"** 工作负载
- 确保勾选 **MSVC v143** 和 **Windows 10/11 SDK**

## 一键构建

安装好所有工具后，打开 **Developer Command Prompt for VS**，执行：

```
cd D:\workspace\project\sparrow
build-installer.bat
```

构建脚本会自动执行以下步骤：
1. 检查构建工具
2. 构建前端
3. 将前端静态文件复制到后端
4. 构建后端 JAR（Spring Boot 可执行 jar）
5. 复制 JAR 到 Tauri 资源目录
6. **用 jlink 生成精简 JRE 并打包**（约 60-80MB，用户无需安装 Java）
7. 用 Tauri 构建 Windows 安装包

## 手动逐步构建

```powershell
cd D:\workspace\project\sparrow

# 1. 构建前端
cd frontend
npm run build
cd ..

# 2. 复制前端到后端
xcopy /E /I /Y frontend\dist backend\src\main\resources\static

# 3. 构建后端 JAR
cd backend
mvn clean package -DskipTests
cd ..

# 4. 复制 JAR 到 Tauri
copy /Y backend\target\sparrow-*.jar src-tauri\resources\sparrow-backend.jar

# 5. 生成精简 JRE（用 jlink，打包进安装程序，用户无需安装 Java）
if exist src-tauri\resources\jre rmdir /s /q src-tauri\resources\jre
jlink --add-modules ALL-MODULE-PATH --strip-debug --no-header-files --no-man-pages --compress=2 --output src-tauri\resources\jre

# 6. 构建 Windows 安装包
cd src-tauri
cargo tauri build --bundles nsis
```

> 首次构建 `tauri-cli` 需要先安装：`cargo install tauri-cli`

## 产物位置

安装包位于：

```
src-tauri\target\release\bundle\nsis\Sparrow_1.0.0_x64-setup.exe
```

## 安装包功能

- 可选择安装到任意目录
- 自动创建开始菜单快捷方式
- **内置精简版 JRE**（用户无需安装 Java）
- 内置 SQLite 数据库（无需 MySQL）
- 本地文件存储（无需 MinIO）
- 支持中英文安装界面

## 默认登录

- 用户名：`root`
- 密码：`Root@123.`

## 架构说明

Tauri 桌面应用的工作方式：

```
┌─────────────────────────────────────────────┐
│              Tauri 窗口                      │
│  ┌───────────────────────────────────────┐  │
│  │   加载 http://localhost:8195          │  │
│  │   (后端静态资源)                       │  │
│  └───────────────────────────────────────┘  │
│              ↕ 同源请求                      │
│  ┌───────────────────────────────────────┐  │
│  │   Spring Boot 后端 (内置 JRE 运行)    │  │
│  │   - API (/api/...)                    │  │
│  │   - SQLite 数据库                     │  │
│  │   - 本地文件存储                       │  │
│  └───────────────────────────────────────┘  │
│              ↑                               │
│  ┌───────────────────────────────────────┐  │
│  │   内置精简 JRE (resources/jre/)       │  │
│  │   由 jlink 生成，约 60-80MB           │  │
│  └───────────────────────────────────────┘  │
└─────────────────────────────────────────────┘
```

后端 JAR 由 Tauri 启动时自动用内置 JRE 运行，窗口直接加载后端地址，前后端同源，cookie 认证正常工作。

**Java 查找优先级（启动时）：**
1. 内置 JRE（`resources/jre/bin/java.exe`）← 首选
2. 安装目录旁边的 `jre/` 文件夹（便携安装模式）
3. `JAVA_HOME` 环境变量
4. 系统 PATH 中的 `java`

## 排查问题

如果安装后打开显示 `ERR_CONNECTION_REFUSED`：

1. 检查后端日志：`C:\Users\<你的用户名>\.sparrow\backend.log`
2. 确认内置 JRE 存在：安装目录下的 `resources\jre\bin\java.exe`
3. 如果 JRE 不存在，说明安装包构建时缺少 jlink 步骤，需重新构建

## 已修改的文件

| 文件 | 修改内容 |
|------|---------|
| `backend/pom.xml` | 移除 MySQL 和 MinIO 依赖，添加 SQLite JDBC |
| `backend/src/main/resources/application.yml` | 数据库改为 SQLite JDBC URL |
| `backend/src/main/resources/schema.sql` | 添加默认用户初始化 SQL |
| `backend/.../config/MybatisPlusConfig.java` | DbType 改为 SQLITE，移除重复 @MapperScan |
| `backend/.../model/User.java` | 添加 @TableName 适配 SQLite 保留字 |
| `backend/.../constant/System.java` | 默认用户 ID 从 0 改为 1 |
| `backend/.../service/PackageBuildTask.java` | 使用 LocalStorageService 替代 MinioService |
| `backend/.../service/PackageRecordService.java` | 同上 |
| `src-tauri/src/lib.rs` | 窗口加载后端地址，内置 JRE 查找逻辑，日志输出到文件 |
| `src-tauri/tauri.conf.json` | 添加 NSIS 安装配置和 CSP 策略 |
| `src-tauri/capabilities/default.json` | 添加网络请求权限 |
| `build-installer.bat` | 添加 jlink 步骤，内置精简 JRE |
