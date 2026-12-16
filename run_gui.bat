@echo off
title VAYGO - Smart College Ride-Sharing Platform (GUI)
echo Starting VAYGO GUI Desktop Application...

if exist "C:\Program Files\Java\jdk-26.0.1\bin\java.exe" (
    "C:\Program Files\Java\jdk-26.0.1\bin\java.exe" -cp "bin;lib\*;resources" com.vaygo.Main
) else (
    java -cp "bin;lib\*;resources" com.vaygo.Main
)
