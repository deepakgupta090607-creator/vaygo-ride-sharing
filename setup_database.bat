@echo off
title VAYGO - Setup MySQL Database
echo ======================================================================
echo   VAYGO - MySQL Database Setup
echo   Tagline: "Your Route. Your People. Your Ride."
echo ======================================================================
echo.
echo Importing schema, triggers, views, stored procedures, and seed data into MySQL...
echo When prompted, please enter your MySQL root password:
echo.

if exist "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" (
    "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\vaygo.sql
) else (
    mysql -u root -p < database\vaygo.sql
)

if %ERRORLEVEL% equ 0 (
    echo.
    echo ======================================================================
    echo [SUCCESS] VAYGO database 'vaygo_db' created and populated successfully!
    echo ======================================================================
    echo.
    echo Please make sure your password in 'resources\db.properties' matches!
) else (
    echo.
    echo [ERROR] Database setup failed. Please check your MySQL password.
)
pause
