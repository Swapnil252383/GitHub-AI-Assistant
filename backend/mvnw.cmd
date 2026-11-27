@echo off
setlocal
set MAVEN_VERSION=3.9.11
set MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%
set MAVEN_EXE=%MAVEN_HOME%\bin\mvn.cmd
if not exist "%MAVEN_EXE%" (
  echo Downloading Apache Maven %MAVEN_VERSION% (first run only)...
  set ZIP=%TEMP%\apache-maven-%MAVEN_VERSION%-bin.zip
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip' -OutFile '%TEMP%\apache-maven-%MAVEN_VERSION%-bin.zip'; New-Item -ItemType Directory -Force -Path '%USERPROFILE%\.m2\wrapper\dists' | Out-Null; Expand-Archive -Force '%TEMP%\apache-maven-%MAVEN_VERSION%-bin.zip' '%USERPROFILE%\.m2\wrapper\dists'"
  if errorlevel 1 exit /b 1
)
call "%MAVEN_EXE%" %*
exit /b %ERRORLEVEL%
