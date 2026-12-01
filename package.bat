@echo off
REM ---------------------------------------------------------------------
REM  Packages Modern Expense Tracker into a standalone executable JAR
REM ---------------------------------------------------------------------
setlocal

cd /d "%~dp0"

echo Building application...
call build.bat
if errorlevel 1 (
    echo [ERROR] Build failed. Cannot create JAR.
    exit /b 1
)

if not exist dist mkdir dist

echo Creating manifest...
echo Manifest-Version: 1.0> build\MANIFEST.MF
echo Main-Class: Main>> build\MANIFEST.MF
echo Class-Path: ../lib/sqlite-jdbc-3.45.1.0.jar ../lib/slf4j-api-2.0.9.jar ../lib/slf4j-nop-2.0.9.jar ../lib/mysql-connector-j-8.0.33.jar ../lib/flatlaf-3.4.1.jar lib/sqlite-jdbc-3.45.1.0.jar lib/slf4j-api-2.0.9.jar lib/slf4j-nop-2.0.9.jar lib/mysql-connector-j-8.0.33.jar lib/flatlaf-3.4.1.jar>> build\MANIFEST.MF

echo Creating dist\ExpenseManager.jar...
jar cvfm dist\ExpenseManager.jar build\MANIFEST.MF -C build\classes .

if errorlevel 1 (
    echo [ERROR] JAR creation failed.
    exit /b 1
)

echo.
echo =========================================================
echo  Package successful!
echo  Runnable JAR created at: dist\ExpenseManager.jar
echo  You can double-click it or run: java -jar dist\ExpenseManager.jar
echo =========================================================
endlocal
