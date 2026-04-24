@echo off
echo ===================================================
echo     SkyBook - Airline Reservation System
echo ===================================================
echo.

REM Compile all Java sources
echo [1/2] Compiling...
javac -Xlint:none -d out -cp "lib\mysql-connector-j-8.3.0.jar;lib\openpdf-1.3.30.jar" src\com\airline\Main.java src\com\airline\model\*.java src\com\airline\dao\*.java src\com\airline\service\*.java src\com\airline\ui\*.java src\com\airline\util\*.java

if %ERRORLEVEL% neq 0 (
    echo.
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)

echo [1/2] Compilation successful.
echo.

REM Run the application
echo [2/2] Launching SkyBook...
java -cp "out;lib\mysql-connector-j-8.3.0.jar;lib\openpdf-1.3.30.jar" com.airline.Main

pause
