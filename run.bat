@echo off
echo ============================================
echo   Mini HMS - Hospital Management System
echo ============================================
echo.

echo [1/2] Compiling...
javac -cp "lib\flatlaf-3.5.4.jar" -d out src\main\java\com\hms\model\*.java src\main\java\com\hms\exception\*.java src\main\java\com\hms\util\*.java src\main\java\com\hms\service\*.java src\main\java\com\hms\gui\*.java src\main\java\com\hms\Main.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)

echo [OK] Compiled successfully.
echo.
echo [2/2] Launching...
echo.
java --enable-native-access=ALL-UNNAMED -cp "out;lib\flatlaf-3.5.4.jar" com.hms.Main
