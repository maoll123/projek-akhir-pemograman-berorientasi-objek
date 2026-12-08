@echo off
setlocal
title Nusantara Cargo - JavaFX Desktop Application

echo =========================================================================
echo    NUSANTARA CARGO LOGISTICS ^& COLD-CHAIN FREIGHT MANAGEMENT SYSTEM
echo                       Desktop Edition (JavaFX)
echo =========================================================================
echo.

:: 1. Verifikasi Direktori JavaFX SDK
if not exist "javafx-sdk\lib" (
    echo [ERROR] Folder javafx-sdk\lib tidak ditemukan!
    echo Pastikan folder javafx-sdk berada di dalam root direktori proyek.
    pause
    exit /b 1
)

:: 2. Kompilasi Source Code jika folder out belum ada
if not exist "out\com\nusantaracargo\Main.class" (
    echo [INFO] Mengompilasi source code proyek ke folder out...
    if not exist "out" mkdir out
    javac --module-path "javafx-sdk\lib" --add-modules javafx.controls,javafx.fxml -d out src\com\nusantaracargo\contract\*.java src\com\nusantaracargo\exception\*.java src\com\nusantaracargo\model\*.java src\com\nusantaracargo\repository\*.java src\com\nusantaracargo\ui\*.java src\com\nusantaracargo\*.java
    if errorlevel 1 (
        echo [ERROR] Kompilasi gagal! Periksa instalasi JDK Anda.
        pause
        exit /b 1
    )
)

:: 3. Pastikan berkas styling CSS disalin ke folder out
if not exist "out\com\nusantaracargo\ui\style.css" (
    if not exist "out\com\nusantaracargo\ui" mkdir "out\com\nusantaracargo\ui"
    copy /y "src\com\nusantaracargo\ui\style.css" "out\com\nusantaracargo\ui\style.css" >nul
)

:: 4. Jalankan Aplikasi JavaFX
echo [INFO] Menjalankan aplikasi Nusantara Cargo JavaFX GUI...
echo.
java --module-path "javafx-sdk\lib" --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics -cp out com.nusantaracargo.Main

if errorlevel 1 (
    echo.
    echo [PERINGATAN] Aplikasi ditutup dengan status error (Code: %errorlevel%).
    pause
)
endlocal
