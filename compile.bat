
@echo off
setlocal
title VAYGO Java Compiler

echo ==========================================
echo       VAYGO PROJECT COMPILATION
echo ==========================================

if not exist "bin" mkdir "bin"

where javac >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java JDK not found.
    pause
    exit /b 1
)

if not exist "lib\mysql-connector-j.jar" (
    echo ERROR: JDBC connector missing.
    pause
    exit /b 1
)

set "JAVAC_EXE=javac"
if exist "C:\Program Files\Java\jdk-26.0.1\bin\javac.exe" (
    set "JAVAC_EXE=C:\Program Files\Java\jdk-26.0.1\bin\javac.exe"
)

echo Generating source list...

powershell -NoProfile -Command "$files = Get-ChildItem -Path '.\src' -Recurse -Filter '*.java' | ForEach-Object { (Resolve-Path -Relative $_.FullName) -replace '\\','/' }; if (!$files) { exit 1 }; Set-Content -Path '.\sources.txt' -Value $files -Encoding ascii"

if errorlevel 1 (
    echo ERROR: Could not find Java source files.
    pause
    exit /b 1
)

echo Compiling all Java files with %JAVAC_EXE%...

"%JAVAC_EXE%" -encoding UTF-8 -cp "lib\*" -d "bin" @sources.txt

if errorlevel 1 goto failed

del sources.txt

copy /y "resources\db.properties" "bin\db.properties" >nul

echo.
echo ==========================================
echo BUILD SUCCESS
echo VAYGO compiled successfully!
echo ==========================================
pause
exit /b 0

:failed
echo.
echo BUILD FAILED
del sources.txt
pause
exit /b 1
