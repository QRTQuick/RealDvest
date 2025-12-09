@echo off
echo RealDvest Chat App Setup
echo ========================
echo.

set /p JAVAFX_HOME=Enter JavaFX SDK path (e.g., C:\javafx-sdk-20.0.2): 
set /p LIB_HOME=Enter libraries directory (e.g., C:\java_libraries): 

echo Creating run.bat with your configuration...

(
echo @echo off
echo set JAVAFX_HOME=%JAVAFX_HOME%
echo set LIB_HOME=%LIB_HOME%
echo set JAVAFX_LIB=%%JAVAFX_HOME%%\lib
echo set LIBS=%%LIB_HOME%%\gson-2.10.1.jar;%%LIB_HOME%%\okhttp-4.12.0.jar;%%LIB_HOME%%\okio-3.6.0.jar;%%LIB_HOME%%\richtextfx-fat-0.10.9.jar
echo.
echo if not exist out mkdir out
echo.
echo echo Compiling...
echo javac -cp ".;%%LIBS%%;%%JAVAFX_LIB%%\*" -d out src\app\Main.java src\controllers\*.java src\firebase\*.java src\models\*.java
echo.
echo if %%errorlevel%% neq 0 ^(
echo     echo Compilation failed.
echo     pause
echo     exit /b
echo ^)
echo.
echo echo Running...
echo java -cp "out;%%LIBS%%" --module-path %%JAVAFX_LIB%% --add-modules javafx.controls,javafx.fxml app.Main
echo pause
) > run.bat

echo.
echo Setup complete! Use 'run.bat' to compile and run the application.
pause