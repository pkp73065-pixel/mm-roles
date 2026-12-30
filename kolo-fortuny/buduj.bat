@echo off
rem Wymaga zainstalowanego JDK 21. Pobiera Gradle 9.2.1 i buduje moda.
cd /d "%~dp0"
set G=gradle-9.2.1
if not exist "%G%\bin\gradle.bat" (
  powershell -NoProfile -Command "Invoke-WebRequest https://services.gradle.org/distributions/gradle-9.2.1-bin.zip -OutFile gradle.zip; Expand-Archive gradle.zip ."
  del gradle.zip
)
call "%G%\bin\gradle.bat" build
echo.
echo Gotowy mod: build\libs\kolofortuny-1.0.0.jar
pause
