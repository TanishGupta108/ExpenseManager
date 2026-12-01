@echo off
REM ---------------------------------------------------------------------
REM  Compiles and runs the test suite against a throwaway in-memory
REM  database. Your real data file is never touched.
REM ---------------------------------------------------------------------
setlocal

cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] javac was not found on the PATH.
    exit /b 1
)

if not exist build\classes mkdir build\classes
if not exist build\test-classes mkdir build\test-classes

echo Compiling application...
javac -encoding UTF-8 -nowarn -cp "lib\*" -d build\classes ^
      src\Main.java ^
      src\model\*.java ^
      src\dao\*.java ^
      src\db\*.java ^
      src\util\*.java ^
      src\ui\*.java
if errorlevel 1 (
    echo [ERROR] Application compilation failed.
    exit /b 1
)

echo Compiling tests...
javac -encoding UTF-8 -nowarn -cp "build\classes;lib\*" -d build\test-classes ^
      test\TestRunner.java
if errorlevel 1 (
    echo [ERROR] Test compilation failed.
    exit /b 1
)

echo Running tests...
echo.
java -cp "build\classes;build\test-classes;lib\*" TestRunner
endlocal
