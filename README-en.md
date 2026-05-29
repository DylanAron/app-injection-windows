# Sparrow

<div align="center">
  <img src="frontend/public/sparrow.svg" alt="sparrow" width="120" />
</div>

Lightweight fullstack project built with Spring Boot + React + Tauri, packageable as a standalone Windows desktop application.

## Features

- Light / Dark mode
- Full multi-language support (Chinese, English)
- User login & registration
- Role-based access control
- Configurable system settings
- API key authentication
- Basic CRUD (user management)
- Email verification for password reset
- Bulk APK channel package building

## Tech Stack

| Category | Technology |
|----------|------------|
| Backend | Java 17, Spring Boot 3.5, sa-token, mybatis-plus |
| Frontend | React 19, Vite 7, Mantine UI |
| Database | SQLite (embedded, no installation needed) |
| Desktop | Tauri 2.x (Rust), NSIS installer |

## Data Directory

All application data is stored under the user home directory:

```
C:\Users\<YourUsername>\.sparrow\
├── data\
│   └── sparrow.db          # SQLite database (users, projects, channels, etc.)
├── apks\                   # Generated APK files
└── temp\                   # Temporary build files
```

> To backup data, simply copy the entire `.sparrow` directory.

## Quick Start

### Windows Desktop App

See [Desktop Build Guide](DESKTOP_BUILD_GUIDE.md)

### Run JAR Directly

```bash
cd backend
mvn clean package -DskipTests
java -jar target/sparrow-*.jar
```

Visit `http://localhost:8080` in your browser.

## Default Login

- Username: `root`
- Password: `Root@123.`

## License

MIT License
