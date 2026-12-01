@echo off
REM ---------------------------------------------------------------------
REM  Simple Expense Manager — compile everything into build\classes
REM  Needs only a JDK (8 or newer) on the PATH.
REM ---------------------------------------------------------------------
setlocal

cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] javac was not found on the PATH.
    echo         Install a JDK and make sure its bin folder is on the PATH.
    exit /b 1
)

if not exist build\classes mkdir build\classes

echo Compiling...
javac -encoding UTF-8 -nowarn -cp "lib\*" -d build\classes ^
      src\Main.java ^
      src\model\*.java ^
      src\dao\*.java ^
      src\db\*.java ^
      src\util\*.java ^
      src\ui\*.java

if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed. Fix the errors above and try again.
    exit /b 1
)

echo.
echo Build finished. Start the application with run.bat
endlocal
