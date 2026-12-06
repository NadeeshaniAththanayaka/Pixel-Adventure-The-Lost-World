@echo off
cd /d "%~dp0"
java -jar PixelAdventure.jar
if errorlevel 1 pause
