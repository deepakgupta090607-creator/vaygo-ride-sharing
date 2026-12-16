@echo off
title VAYGO - Smart College Ride-Sharing Platform (Console Mode)
echo Starting VAYGO Interactive Console Application...

if exist "C:\Program Files\Java\jdk-26.0.1\bin\java.exe" (
    "C:\Program Files\Java\jdk-26.0.1\bin\java.exe" -cp "bin;lib\mysql-connector-j.jar;lib\flatlaf-3.5.4.jar;resources" com.vaygo.Main --cli
) else (
    java -cp "bin;lib\mysql-connector-j.jar;lib\flatlaf-3.5.4.jar;resources" com.vaygo.Main --cli
)
pause
