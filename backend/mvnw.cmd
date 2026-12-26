@REM Maven Wrapper for Windows
@REM Downloads Maven if not installed and runs it
@echo off
setlocal

set MAVEN_PROJECTBASEDIR=%~dp0
set MAVEN_WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties

if exist "%MAVEN_WRAPPER_PROPERTIES%" (
    for /f "tokens=1,* delims==" %%a in ('findstr /B "distributionUrl=" "%MAVEN_WRAPPER_PROPERTIES%"') do set MAVEN_DIST_URL=%%b
)

if "%MAVEN_DIST_URL%"=="" set MAVEN_DIST_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.tar.gz

for %%F in ("%MAVEN_DIST_URL%") do set ARCHIVE_NAME=%%~nxF
set DIR_NAME=%ARCHIVE_NAME%
set DIR_NAME=%DIR_NAME:-bin.tar.gz=%
set DIR_NAME=%DIR_NAME:.tar.gz=%
set DIR_NAME=%DIR_NAME:-bin.tgz=%
set DIR_NAME=%DIR_NAME:.tgz=%
set DIR_NAME=%DIR_NAME:-bin.zip=%
set DIR_NAME=%DIR_NAME:.zip=%

set DISTS_DIR=%USERPROFILE%\.m2\wrapper\dists
set MAVEN_HOME=%DISTS_DIR%\%DIR_NAME%

if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo Downloading Maven from %MAVEN_DIST_URL% ...
    if not exist "%DISTS_DIR%" mkdir "%DISTS_DIR%"
    powershell -Command "Invoke-WebRequest -Uri '%MAVEN_DIST_URL%' -OutFile '%TEMP%\%ARCHIVE_NAME%'"
    echo %ARCHIVE_NAME% | findstr /I "\.tar\.gz$ \.tgz$" >nul
    if not errorlevel 1 (
        tar -xzf "%TEMP%\%ARCHIVE_NAME%" -C "%DISTS_DIR%"
    ) else (
        powershell -Command "Expand-Archive -Path '%TEMP%\%ARCHIVE_NAME%' -DestinationPath '%DISTS_DIR%' -Force"
    )
    del "%TEMP%\%ARCHIVE_NAME%"
)

set PATH=%MAVEN_HOME%\bin;%PATH%
call "%MAVEN_HOME%\bin\mvn.cmd" %*
endlocal
