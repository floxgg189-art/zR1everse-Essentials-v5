@echo off
cd /d "%~dp0"
call gradlew.bat build
if errorlevel 1 (echo. & echo FEHLER - bitte Screenshot an Claude schicken) else (echo. & echo FERTIG - die .jar liegt in build\libs & explorer build\libs)
pause
