@echo off
chcp 65001 >nul
echo ========================================
echo   Sparrow Build Package
echo ========================================
echo.

:: Set JDK Path
set "JDK_PATH=D:\install\jdk17"

:: Check JDK
"%JDK_PATH%\bin\java.exe" -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] JDK not found at %JDK_PATH%
    echo Please install JDK 17+ or update JDK_PATH in this script
    pause
    exit /b 1
)
echo [OK] JDK found at %JDK_PATH%

:: Check Maven
where mvn >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Maven not found
    pause
    exit /b 1
)
echo [OK] Maven found

:: Check Node.js
where node >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Node.js not found
    pause
    exit /b 1
)
echo [OK] Node.js found

set "PROJECT_ROOT=%~dp0"
set "OUTPUT_DIR=%PROJECT_ROOT%build-output"

echo.
echo ========================================
echo   Start Building...
echo ========================================
echo.

:: 1. Build Frontend
echo [1/4] Building Frontend...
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
echo [2/4] Copying frontend resources...
cd /d "%PROJECT_ROOT%"
if not exist "backend\src\main\resources\static" mkdir "backend\src\main\resources\static"
xcopy /E /Y /I "frontend\dist\*" "backend\src\main\resources\static\"
echo [OK] Frontend resources copied

:: 3. Build backend
echo [3/4] Building Backend JAR...
cd /d "%PROJECT_ROOT%backend"
call mvn clean package -DskipTests
if errorlevel 1 (
    echo [ERROR] Maven build failed
    pause
    exit /b 1
)
echo [OK] Backend build complete

:: 4. Create installer
echo [4/4] Creating installer...
cd /d "%PROJECT_ROOT%"

:: Clean and create output directory
if exist "%OUTPUT_DIR%" rmdir /S /Q "%OUTPUT_DIR%"
mkdir "%OUTPUT_DIR%"
mkdir "%OUTPUT_DIR%\jar-input"

:: Copy JAR file
copy "backend\target\sparrow-0.2.1.jar" "%OUTPUT_DIR%\jar-input\"

:: Use jpackage to create app-image
"%JDK_PATH%\bin\jpackage.exe" ^
    --name Sparrow ^
    --input "%OUTPUT_DIR%\jar-input" ^
    --main-jar sparrow-0.2.1.jar ^
    --main-class org.springframework.boot.loader.launch.JarLauncher ^
    --type app-image ^
    --dest "%OUTPUT_DIR%" ^
    --description "Sparrow - Android APK Channel Package Manager" ^
    --vendor "Sparrow"

if errorlevel 1 (
    echo [ERROR] jpackage app-image failed
    pause
    exit /b 1
)
echo [OK] App Image created

:: Create exe installer
"%JDK_PATH%\bin\jpackage.exe" ^
    --name Sparrow ^
    --app-image "%OUTPUT_DIR%\Sparrow" ^
    --type exe ^
    --dest "%OUTPUT_DIR%" ^
    --win-dir-chooser ^
    --win-menu ^
    --win-shortcut ^
    --win-per-user-install ^
    --description "Sparrow - Android APK Channel Package Manager" ^
    --vendor "Sparrow"

if errorlevel 1 (
    echo [ERROR] Installer creation failed
    pause
    exit /b 1
)

:: Rename installer
if exist "%OUTPUT_DIR%\Sparrow-1.0.exe" (
    move /Y "%OUTPUT_DIR%\Sparrow-1.0.exe" "%OUTPUT_DIR%\Sparrow_1.0.0_x64-setup.exe"
)

echo.
echo ========================================
echo   Build Complete!
echo ========================================
echo.
echo Installer: %OUTPUT_DIR%\Sparrow_1.0.0_x64-setup.exe
echo.
echo Shortcuts:
echo   - App Image: %OUTPUT_DIR%\Sparrow\
echo   - JAR File: %OUTPUT_DIR%\jar-input\sparrow-0.2.1.jar
echo.

:: Clean temp files
rmdir /S /Q "%OUTPUT_DIR%\jar-input" 2>nul

pause
