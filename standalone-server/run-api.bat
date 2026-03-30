@echo off
REM JDK only — no Maven. Java 17+ recommended.
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
  del sources.txt 2>nul
  exit /b 1
)
del sources.txt
echo API: http://localhost:8080/api
java -cp out com.frauddetection.standalone.StandaloneServer
