@echo off
cd /d "%~dp0"

set DB_NAME=cs166_nba
set DB_PORT=5432
set DB_USER=postgres

if not exist out mkdir out
javac -d out -cp "lib\*" src\*.java
if errorlevel 1 exit /b 1

java -cp "out;lib\*" NBADatabase %DB_NAME% %DB_PORT% %DB_USER%
