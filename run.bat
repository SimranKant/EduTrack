@echo off
setlocal
echo ========================================================
echo  Starting PAMCA502 Digital Assignment Submission Tracker
echo ========================================================

set "M2=%USERPROFILE%\.m2\repository"
set "FX_BASE=%M2%\org\openjfx\javafx-base\21.0.6\javafx-base-21.0.6-win.jar;%M2%\org\openjfx\javafx-base\21.0.6\javafx-base-21.0.6.jar"
set "FX_CTRL=%M2%\org\openjfx\javafx-controls\21.0.6\javafx-controls-21.0.6-win.jar;%M2%\org\openjfx\javafx-controls\21.0.6\javafx-controls-21.0.6.jar"
set "FX_GRAPH=%M2%\org\openjfx\javafx-graphics\21.0.6\javafx-graphics-21.0.6-win.jar;%M2%\org\openjfx\javafx-graphics\21.0.6\javafx-graphics-21.0.6.jar"
set "FX_FXML=%M2%\org\openjfx\javafx-fxml\21.0.6\javafx-fxml-21.0.6-win.jar;%M2%\org\openjfx\javafx-fxml\21.0.6\javafx-fxml-21.0.6.jar"
set "SQLITE=%M2%\org\xerial\sqlite-jdbc\3.43.0.0\sqlite-jdbc-3.43.0.0.jar"

set "CP=target\classes;%FX_BASE%;%FX_CTRL%;%FX_GRAPH%;%FX_FXML%;%SQLITE%"

if not exist "target\classes\Main.class" (
    echo Compiling sources...
    if not exist "target\classes" mkdir target\classes
    dir /s /b src\*.java > sources.txt
    javac -d target\classes -cp "%CP%" -encoding UTF-8 @sources.txt
    del sources.txt
)

echo Launching JavaFX application...
java -cp "%CP%" Launcher
pause
