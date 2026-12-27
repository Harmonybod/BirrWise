@echo off
REM Compiles and starts BirrWise. Needs JDK 21 or newer.
cd /d "%~dp0"
javac --release 21 -encoding UTF-8 -d bin --module-path lib --add-modules javafx.controls src\birrwise\model\*.java src\birrwise\service\*.java src\birrwise\ui\*.java
if errorlevel 1 (
    pause
    exit /b 1
)
copy /y src\birrwise\ui\style.css bin\birrwise\ui\ >nul
java --module-path lib --add-modules javafx.controls --enable-native-access=javafx.graphics -cp bin birrwise.ui.BirrWiseApp
if errorlevel 1 pause
