@echo off
REM ---------------------------------------------------------------------
REM  Starts the Simple Expense Manager.
REM  The database file data\expense_manager.db is created automatically
REM  the first time you run this.
REM ---------------------------------------------------------------------
setlocal

cd /d "%~dp0"

if not exist build\classes\Main.class (
    echo Application not built yet - building it now...
    call "%~dp0build.bat"
    if errorlevel 1 exit /b 1
)

java -cp "build\classes;lib\*" Main
endlocal
