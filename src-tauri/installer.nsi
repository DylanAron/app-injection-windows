!include "MUI2.nsh"
!include "FileFunc.nsh"
!include "LogicLib.nsh"
!include "StrFunc.nsh"
!include "nsProcess.nsh"

; Tauri NSIS Template with MySQL Import

!define PRODUCTNAME "Sparrow"
!define VERSION "1.0.0"
!define INSTALLMODE "currentUser"

; Interface Settings
!define MUI_ABORTWARNING
!define MUI_ICON "icons\icon.ico"
!define MUI_UNICON "icons\icon.ico"

; Pages
!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_DIRECTORY

; Custom MySQL Import Page
Page custom MySQLImportPage MySQLImportPageLeave

!insertmacro MUI_PAGE_INSTFILES
!insertmacro MUI_PAGE_FINISH

!insertmacro MUI_UNPAGE_WELCOME
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_UNPAGE_FINISH

; Languages
!insertmacro MUI_LANGUAGE "SimpChinese"
!insertmacro MUI_LANGUAGE "English"

; Variables
Var MySQLFilePath
Var ImportMySQL

; Custom Page for MySQL Import
Function MySQLImportPage
    !insertmacro MUI_HEADER_TEXT "MySQL 数据导入" "选择是否从现有 MySQL 数据库导入数据"
    
    nsDialogs::Create 1018
    Pop $0
    
    ${If} $0 == error
        Abort
    ${EndIf}
    
    ; Checkbox for import
    ${NSD_CreateCheckbox} 10u 10u 100% 12u "导入现有 MySQL 数据到 Sparrow"
    Pop $ImportMySQL
    
    ; Label
    ${NSD_CreateLabel} 10u 30u 100% 12u "MySQL SQL 文件路径:"
    Pop $0
    
    ; Text box for file path
    ${NSD_CreateText} 10u 45u 280u 12u ""
    Pop $MySQLFilePath
    
    ; Browse button
    ${NSD_CreateBrowseButton} 295u 45u 50u 12u "浏览..."
    Pop $0
    ${NSD_OnClick} $0 OnBrowseMySQL
    
    ; Info label
    ${NSD_CreateLabel} 10u 70u 100% 40u "注意: 导入会将 MySQL 数据转换为 SQLite 格式并覆盖现有数据。$
$
如果不导入，将使用默认的空白数据库。"
    Pop $0
    
    nsDialogs::Show
FunctionEnd

Function OnBrowseMySQL
    nsDialogs::SelectFileDialog "open" "" "SQL Files (*.sql)|*.sql|All Files (*.*)|*.*"
    Pop $0
    ${If} $0 != ""
        ${NSD_SetText} $MySQLFilePath $0
    ${EndIf}
FunctionEnd

Function MySQLImportPageLeave
    ${NSD_GetState} $ImportMySQL $0
    ${If} $0 == 1
        ${NSD_GetText} $MySQLFilePath $0
        ${If} $0 == ""
            MessageBox MB_OK "请选择 MySQL SQL 文件"
            Abort
        ${EndIf}
        ${IfNot} ${FileExists} $0
            MessageBox MB_OK "文件不存在: $0"
            Abort
        ${EndIf}
    ${EndIf}
FunctionEnd

; Main Installation Section
Section "Install"
    ; Copy main executable
    SetOutPath "$INSTDIR"
    File "$%TAURI_INSTALLER_OUTPUT%\app.exe"
    Rename "$INSTDIR\app.exe" "$INSTDIR\Sparrow.exe"
    
    ; Create resources directory
    CreateDirectory "$INSTDIR\resources"
    SetOutPath "$INSTDIR\resources"
    
    ; Copy resources
    File "$%TAURI_INSTALLER_OUTPUT%\resources\sparrow-backend.jar"
    File "$%TAURI_INSTALLER_OUTPUT%\resources\mysql-import.exe"
    
    ; Copy JRE
    SetOutPath "$INSTDIR\resources\jre"
    File /r "$%TAURI_INSTALLER_OUTPUT%\resources\jre\*.*"
    
    ; Create data directories
    CreateDirectory "$LOCALAPPDATA\.sparrow\data"
    CreateDirectory "$LOCALAPPDATA\.sparrow\apks"
    CreateDirectory "$LOCALAPPDATA\.sparrow\temp"
    
    ; Import MySQL data if selected
    ${NSD_GetState} $ImportMySQL $0
    ${If} $0 == 1
        ${NSD_GetText} $MySQLFilePath $MySQLFilePath
        DetailPrint "Importing MySQL data from: $MySQLFilePath"
        
        ; Run mysql-import tool
        nsExec::ExecToLog '"$INSTDIR\resources\mysql-import.exe" -i "$MySQLFilePath" -y'
        Pop $0
        ${If} $0 != 0
            MessageBox MB_OK "MySQL 数据导入失败，将使用默认数据库。"
        ${EndIf}
    ${EndIf}
    
    ; Create shortcuts
    CreateDirectory "$SMPROGRAMS\Sparrow"
    CreateShortcut "$SMPROGRAMS\Sparrow\Sparrow.lnk" "$INSTDIR\Sparrow.exe"
    CreateShortcut "$SMPROGRAMS\Sparrow\Uninstall.lnk" "$INSTDIR\Uninstall.exe"
    CreateShortcut "$DESKTOP\Sparrow.lnk" "$INSTDIR\Sparrow.exe"
    
    ; Write registry
    WriteRegStr HKCU "Software\Sparrow" "InstallDir" "$INSTDIR"
    WriteRegStr HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\Sparrow" "DisplayName" "Sparrow"
    WriteRegStr HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\Sparrow" "UninstallString" "$INSTDIR\Uninstall.exe"
    
    ; Write uninstaller
    WriteUninstaller "$INSTDIR\Uninstall.exe"
SectionEnd

; Uninstaller Section
Section "Uninstall"
    ; Kill Java processes (backend)
    DetailPrint "Stopping Sparrow backend..."
    nsProcess::KillProcess "java.exe"
    nsProcess::KillProcess "javaw.exe"
    
    ; Wait a moment for processes to terminate
    Sleep 2000
    
    ; Remove shortcuts
    Delete "$SMPROGRAMS\Sparrow\Sparrow.lnk"
    Delete "$SMPROGRAMS\Sparrow\Uninstall.lnk"
    RMDir "$SMPROGRAMS\Sparrow"
    Delete "$DESKTOP\Sparrow.lnk"
    
    ; Remove files
    RMDir /r "$INSTDIR\resources"
    Delete "$INSTDIR\Sparrow.exe"
    Delete "$INSTDIR\Uninstall.exe"
    RMDir "$INSTDIR"
    
    ; Remove user data directory
    DetailPrint "Removing user data..."
    RMDir /r "$LOCALAPPDATA\.sparrow"
    
    ; Remove registry
    DeleteRegKey HKCU "Software\Sparrow"
    DeleteRegKey HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\Sparrow"
SectionEnd
