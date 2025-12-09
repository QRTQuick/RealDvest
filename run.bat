@echo off
set JAVAFX_HOME=C:\javafx-sdk-20.0.2
set LIB_HOME=C:\java_libaries
set JAVAFX_LIB=%JAVAFX_HOME%\lib
set LIBS=%LIB_HOME%\gson-2.10.1.jar;%LIB_HOME%\okhttp-4.9.3.jar;%LIB_HOME%\okio-2.10.0.jar;%LIB_HOME%\kotlin-stdlib-1.9.21.jar

if not exist out mkdir out

echo Compiling...
javac -cp ".;%LIBS%;%JAVAFX_LIB%\*" -d out ^
    src\app\Main.java ^
    src\controllers\ChatController.java ^
    src\controllers\LoginController.java ^
    src\controllers\RegisterController.java ^
    src\firebase\FirebaseAuthService.java ^
    src\firebase\FirebaseChatService.java ^
    src\firebase\ChatRoomService.java ^
    src\models\Message.java ^
    src\models\UserSession.java ^
    src\models\ChatRoom.java ^
    src\utils\UserPreferences.java

if %errorlevel% neq 0 (
    echo Compilation failed.
    pause
    exit /b
)

REM Copy FXML files to output directory
if not exist out\ui mkdir out\ui
copy src\ui\*.fxml out\ui\

echo Running...
java -cp "out;%LIBS%" --module-path %JAVAFX_LIB% --add-modules javafx.controls,javafx.fxml app.Main
pause
