@echo off
setlocal enabledelayedexpansion

REM ----------------------------
REM RealDvest JavaFX Chat App Launcher
REM ----------------------------

REM Configuration
set JAVAFX_HOME=C:\javafx-sdk-20.0.2
set LIB_HOME=C:\java_libraries
set SRC_DIR=src
set OUT_DIR=out
set MAIN_CLASS=app.Main

REM Build classpaths
set JAVAFX_LIB=%JAVAFX_HOME%\lib
set CLASSPATH=.
set LIBS=

REM Add external libraries
for %%i in ("%LIB_HOME%\*.jar") do (
    set LIBS=!LIBS!;"%%i"
)

REM Remove leading semicolon if LIBS is not empty
if defined LIBS set LIBS=%LIBS:~1%

REM Complete classpath for compilation
set COMPILE_CP="%SRC_DIR%;%LIBS%;%JAVAFX_LIB%\*"

echo ========================================
echo RealDvest Chat App Builder
echo ========================================

REM Clean previous build
echo Cleaning previous build...
if exist "%OUT_DIR%" rmdir /s /q "%OUT_DIR%"
mkdir "%OUT_DIR%"

REM Compile
echo Compiling...
javac -cp "%COMPILE_CP%" -d "%OUT_DIR%" ^
    "%SRC_DIR%\app\Main.java" ^
    "%SRC_DIR%\controllers\ChatController.java" ^
    "%SRC_DIR%\controllers\LoginController.java" ^
    "%SRC_DIR%\controllers\RegisterController.java" ^
    "%SRC_DIR%\firebase\FirebaseAuthService.java" ^
    "%SRC_DIR%\firebase\FirebaseChatService.java" ^
    "%SRC_DIR%\models\Message.java" ^
    "%SRC_DIR%\models\UserSession.java"

if %errorlevel% neq 0 (
    echo.
    echo Compilation failed!
    pause
    exit /b %errorlevel%
)

echo Compilation successful!

REM Run the application
echo.
echo Starting RealDvest Chat App...
java -cp "%OUT_DIR%;%LIBS%" ^
     --module-path "%JAVAFX_LIB%" ^
     --add-modules javafx.controls,javafx.fxml ^
     %MAIN_CLASS%

echo.
echo Application terminated.
pause