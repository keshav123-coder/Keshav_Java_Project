@echo off
cd /d "%~dp0"
echo Compiling Backend...
javac -d backend/out -sourcepath backend/src backend/src/com/hotel/Main.java

echo Starting Server...
java -cp backend/out com.hotel.Main
pause
