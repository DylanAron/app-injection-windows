@echo off
chcp 65001 >nul
echo ========================================
echo   Sparrow Tauri Build Script
echo ========================================
echo.

:: Set JDK Path for creating JRE
set "JDK_PATH=D:\install\jdk17"

:: Check Rust
where cargo >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Rust not found. Please install Rust from https://rustup.rs
    pause
    exit /b 1
)
echo [OK] Rust found

:: Check Node.js
where node >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Node.js not found
    pause
    exit /b 1
)
echo [OK] Node.js found

:: Check JDK for jlink
"%JDK_PATH%\bin\java.exe" -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] JDK not found at %JDK_PATH%
    pause
    exit /b 1
)
echo [OK] JDK found

set "PROJECT_ROOT=%~dp0"

echo.
echo ========================================
echo   Start Building...
echo ========================================
echo.

:: 1. Build Frontend
echo [1/8] Building Frontend...
cd /d "%PROJECT_ROOT%frontend"
call npm install
if errorlevel 1 (
    echo [ERROR] npm install failed
    pause
    exit /b 1
)
call npm run build
if errorlevel 1 (
    echo [ERROR] Frontend build failed
    pause
    exit /b 1
)
echo [OK] Frontend build complete

:: 2. Copy frontend to backend
echo [2/8] Copying frontend to backend...
cd /d "%PROJECT_ROOT%"
if not exist "backend\src\main\resources\static" mkdir "backend\src\main\resources\static"
xcopy /E /Y /I "frontend\dist\*" "backend\src\main\resources\static\"
echo [OK] Frontend copied

:: 3. Build Backend JAR
echo [3/8] Building Backend JAR...
cd /d "%PROJECT_ROOT%backend"
call mvn clean package -DskipTests
if errorlevel 1 (
    echo [ERROR] Maven build failed
    pause
    exit /b 1
)
echo [OK] Backend JAR built

:: 4. Build mysql-import tool
echo [4/8] Building mysql-import tool...
cd /d "%PROJECT_ROOT%src-tauri\mysql-import"
cargo build --release
if errorlevel 1 (
    echo [ERROR] mysql-import build failed
    pause
    exit /b 1
)
echo [OK] mysql-import built

:: 5. Create JRE using jlink
echo [5/8] Creating JRE with jlink...
cd /d "%PROJECT_ROOT%"

:: Clean JRE directory first
if exist "src-tauri\resources\jre" (
    rmdir /S /Q "src-tauri\resources\jre" 2>nul
    timeout /t 2 /nobreak >nul
)
if not exist "src-tauri\resources" mkdir "src-tauri\resources"

:: Create JRE with all required modules for Spring Boot
"%JDK_PATH%\bin\jlink.exe" --add-modules java.base,java.logging,java.sql,java.desktop,java.management,java.naming,java.security.jgss,java.instrument,jdk.attach,jdk.crypto.ec,jdk.zipfs,jdk.unsupported --strip-debug --compress=2 --no-header-files --no-man-pages --output "src-tauri\resources\jre"
if errorlevel 1 (
    echo [ERROR] jlink failed
    pause
    exit /b 1
)
echo [OK] JRE created

:: 6. Copy resources to Tauri
echo [6/8] Copying resources to Tauri...
if not exist "src-tauri\resources" mkdir "src-tauri\resources"
copy "backend\target\sparrow-0.2.1.jar" "src-tauri\resources\sparrow-backend.jar"
copy "src-tauri\mysql-import\target\release\mysql-import.exe" "src-tauri\resources\mysql-import.exe"
echo [OK] Resources copied

:: 7. Build Tauri (NSIS installer)
echo [7/8] Building Tauri NSIS installer...
cd /d "%PROJECT_ROOT%src-tauri"
cargo tauri build --bundles nsis
if errorlevel 1 (
    echo [ERROR] Tauri build failed
    pause
    exit /b 1
)
echo [OK] Tauri build complete

:: 8. Copy installer to project root
echo [8/8] Copying installer...
cd /d "%PROJECT_ROOT%"
for /f "delims=" %%i in ('dir /b /s "src-tauri\target\release\bundle\nsis\*.exe" 2^>nul') do (
    copy "%%i" "Sparrow_1.0.0_x64-setup.exe"
    echo Installer copied to: Sparrow_1.0.0_x64-setup.exe
)

echo.
echo ========================================
echo   Build Complete!
echo ========================================
echo.
echo Installer: Sparrow_1.0.0_x64-setup.exe
echo.
pause
