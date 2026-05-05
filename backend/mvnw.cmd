@echo off
REM Maven Wrapper script for Windows
REM Downloads and runs Maven

setlocal

set MAVEN_PROJECTBASEDIR=%~dp0
set MAVEN_WRAPPER_PROPERTIES_PATH=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties

REM Default Maven version
set MAVEN_VERSION=3.9.6

REM Read version from properties if available
if exist "%MAVEN_WRAPPER_PROPERTIES_PATH%" (
    for /f "tokens=2 delims==" %%a in ('findstr /i "distributionUrl" "%MAVEN_WRAPPER_PROPERTIES_PATH%"') do (
        for /f "tokens=5 delims=-" %%b in ("%%a") do (
            set MAVEN_VERSION=%%b
        )
    )
)

set MAVEN_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip
set MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%
set MAVEN_CMD=%MAVEN_HOME%\bin\mvn.cmd

REM Download Maven if not present
if not exist "%MAVEN_CMD%" (
    echo Downloading Apache Maven %MAVEN_VERSION%...
    
    if not exist "%MAVEN_HOME%" mkdir "%MAVEN_HOME%"
    
    powershell -Command "Invoke-WebRequest -Uri '%MAVEN_URL%' -OutFile '%TEMP%\maven.zip'"
    powershell -Command "Expand-Archive -Path '%TEMP%\maven.zip' -DestinationPath '%MAVEN_HOME%\..' -Force"
    del "%TEMP%\maven.zip"
)

REM Run Maven
call "%MAVEN_CMD%" %*

endlocal
