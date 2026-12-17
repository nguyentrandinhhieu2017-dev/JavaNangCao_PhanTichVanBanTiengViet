@echo off
chcp 65001 >nul
cd /d "%~dp0"

set "JDK_BIN=C:\Users\PC\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin"
if exist "%JDK_BIN%\java.exe" set "PATH=%JDK_BIN%;%PATH%"

set "SERVER_CLASS=vn.edu.dau.ajp201.de07.mang.MayChuPhanTich"
set "CLIENT_CLASS=vn.edu.dau.ajp201.de07.giaodien.MayKhachPhanTich"
set "BENCH_CLASS=vn.edu.dau.ajp201.de07.test.KiemThuDoHieuNangSongSong"
set "SERVER_BIN=bin\vn\edu\dau\ajp201\de07\mang\MayChuPhanTich.class"

:menu
cls
echo ==============================================
echo   AJP201 - DE TAI D07 (JAVA 21 - TCP)
echo ==============================================
echo 1. Chay Server + Client (Tu dong mo 2 cua so)
echo 2. Mo them Client moi (Demo nhieu client)
echo 3. Chay toan bo 123 JUnit 5 tests
echo 4. Chay Benchmark doc lap
echo 5. Bien dich lai ma nguon
echo 0. Thoat
echo ==============================================
set "choice="
set /p choice=Chon chuc nang (0-5): 

if "%choice%"=="1" goto opt1
if "%choice%"=="2" goto opt2
if "%choice%"=="3" goto opt3
if "%choice%"=="4" goto opt4
if "%choice%"=="5" goto opt5
if "%choice%"=="0" exit /b
goto menu

:opt1
call :ensure_compiled
if errorlevel 1 (
    pause
    goto menu
)
start "AJP201 - Server" cmd /k "chcp 65001 >nul && java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp bin %SERVER_CLASS%"
timeout /t 2 /nobreak >nul
start "AJP201 - Client" cmd /k "chcp 65001 >nul && java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp bin %CLIENT_CLASS%"
goto menu

:opt2
call :ensure_compiled
if errorlevel 1 (
    pause
    goto menu
)
start "AJP201 - Client" cmd /k "chcp 65001 >nul && java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp bin %CLIENT_CLASS%"
goto menu

:opt3
call :ensure_compiled
if errorlevel 1 (
    pause
    goto menu
)
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -jar lib/junit-platform-console-standalone.jar execute --class-path bin --scan-class-path
pause
goto menu

:opt4
call :ensure_compiled
if errorlevel 1 (
    pause
    goto menu
)
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp bin %BENCH_CLASS%
pause
goto menu

:opt5
call :compile
pause
goto menu

:ensure_compiled
if not exist "%SERVER_BIN%" call :compile
exit /b %errorlevel%

:compile
if exist bin rmdir /s /q bin
mkdir bin
powershell -NoProfile -Command "$f = Get-ChildItem -Path src,test -Recurse -Filter *.java | ForEach-Object { (Resolve-Path -Relative $_.FullName).Replace('.\','') }; [IO.File]::WriteAllLines('sources.txt', $f, (New-Object Text.UTF8Encoding $false))"
javac --release 21 -encoding UTF-8 -d bin -cp "lib/junit-platform-console-standalone.jar" @sources.txt
set "COMPILE_ERR=%errorlevel%"
del sources.txt >nul 2>&1
if not "%COMPILE_ERR%"=="0" (
    echo Bien dich that bai! Kiem tra lai JDK 21.
    exit /b 1
)
echo Bien dich thanh cong!
exit /b 0