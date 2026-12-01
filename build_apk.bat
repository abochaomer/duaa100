@echo off
chcp 65001 >nul
setlocal EnableExtensions
title بناء تطبيق ١٠٠ دعاء

set "SRC=%~dp0"
if "%SRC:~-1%"=="\" set "SRC=%SRC:~0,-1%"
set "LOG=%SRC%\build_log.txt"
set "WORK=%LOCALAPPDATA%\duaa100_build"
set "TOOLS=%LOCALAPPDATA%\duaa100_tools"

echo ===== Duaa100 build %DATE% %TIME% ===== > "%LOG%"
echo.
echo  ==============================================
echo     بناء تطبيق ١٠٠ دعاء - الرجاء الانتظار
echo     أول مرة ممكن ياخد ١٠ لـ ٢٠ دقيقة
echo  ==============================================
echo.

rem ---------- 1) Java ----------
set "JAVA_OK="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_OK=1"
if not defined JAVA_OK for %%P in ("%ProgramFiles%\Android\Android Studio\jbr" "%LOCALAPPDATA%\Programs\Android Studio\jbr" "%TOOLS%\jdk") do (
    if not defined JAVA_OK if exist "%%~P\bin\java.exe" (
        set "JAVA_HOME=%%~P"
        set "JAVA_OK=1"
    )
)
if not defined JAVA_OK (
    echo [1/4] تنزيل Java 17 ...
    echo Downloading JDK 17 >> "%LOG%"
    if not exist "%TOOLS%" mkdir "%TOOLS%"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri 'https://aka.ms/download-jdk/microsoft-jdk-17-windows-x64.zip' -OutFile '%TOOLS%\jdk.zip'; Expand-Archive -Force '%TOOLS%\jdk.zip' '%TOOLS%\jdk_tmp'; $d = Get-ChildItem '%TOOLS%\jdk_tmp' -Directory | Select-Object -First 1; Move-Item $d.FullName '%TOOLS%\jdk'; Remove-Item -Recurse -Force '%TOOLS%\jdk_tmp','%TOOLS%\jdk.zip'" >> "%LOG%" 2>&1
    set "JAVA_HOME=%TOOLS%\jdk"
)
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo ERROR: Java not found >> "%LOG%"
    goto fail
)
echo [1/4] Java: %JAVA_HOME%
echo JAVA_HOME=%JAVA_HOME% >> "%LOG%"
set "PATH=%JAVA_HOME%\bin;%PATH%"

rem ---------- 2) Android SDK ----------
set "SDK="
if defined ANDROID_HOME if exist "%ANDROID_HOME%\platforms" set "SDK=%ANDROID_HOME%"
if not defined SDK if defined ANDROID_SDK_ROOT if exist "%ANDROID_SDK_ROOT%\platforms" set "SDK=%ANDROID_SDK_ROOT%"
if not defined SDK if exist "%LOCALAPPDATA%\Android\Sdk\platforms" set "SDK=%LOCALAPPDATA%\Android\Sdk"
if not defined SDK set "SDK=%TOOLS%\sdk"
echo SDK=%SDK% >> "%LOG%"

set "SDKM="
for %%P in ("%SDK%\cmdline-tools\latest\bin\sdkmanager.bat") do if exist "%%~P" set "SDKM=%%~P"
if not defined SDKM (
    echo [2/4] تنزيل أدوات أندرويد ...
    echo Downloading Android cmdline-tools >> "%LOG%"
    if not exist "%SDK%\cmdline-tools" mkdir "%SDK%\cmdline-tools"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri 'https://dl.google.com/android/repository/commandlinetools-win-13114758_latest.zip' -OutFile '%SDK%\clt.zip'; Expand-Archive -Force '%SDK%\clt.zip' '%SDK%\clt_tmp'; if (Test-Path '%SDK%\cmdline-tools\latest') { Remove-Item -Recurse -Force '%SDK%\cmdline-tools\latest' }; Move-Item '%SDK%\clt_tmp\cmdline-tools' '%SDK%\cmdline-tools\latest'; Remove-Item -Recurse -Force '%SDK%\clt_tmp','%SDK%\clt.zip'" >> "%LOG%" 2>&1
    set "SDKM=%SDK%\cmdline-tools\latest\bin\sdkmanager.bat"
)
echo [2/4] تثبيت مكونات أندرويد ١٦ ...
if not exist "%SDK%\licenses" mkdir "%SDK%\licenses"
> "%SDK%\licenses\android-sdk-license" (
    echo 8933bad161af4178b1185d1a37fbf41ea5269c55
    echo d56f5187479451eabf01fb78af6dfcb131a6481e
    echo 24333f8a63b6825ea9c5514f83c2829b004d1fee
)
> "%SDK%\licenses\android-sdk-preview-license" echo 84831b9409646a918e30573bab4c9c91346d8abd
if exist "%SDKM%" (
    call "%SDKM%" --sdk_root="%SDK%" "platforms;android-36" "build-tools;35.0.0" "platform-tools" >> "%LOG%" 2>&1
) else (
    echo WARNING: sdkmanager not available >> "%LOG%"
)
if not exist "%SDK%\platforms" (
    echo ERROR: Android SDK not ready >> "%LOG%"
    goto fail
)

rem ---------- 3) نسخ المشروع لمسار إنجليزي (Gradle لا يحب المسارات العربية) ----------
echo [3/4] تجهيز المشروع ...
robocopy "%SRC%" "%WORK%" /MIR /XD build .gradle .idea /XF build_log.txt *.apk local.properties /NFL /NDL /NJH /NJS /NP >> "%LOG%" 2>&1
set "SDKESC=%SDK:\=\\%"
set "SDKESC=%SDKESC::=\:%"
> "%WORK%\local.properties" echo sdk.dir=%SDKESC%

rem ---------- 4) البناء ----------
echo [4/4] بناء الـ APK ... (لا تقفل النافذة)
pushd "%WORK%"
call gradlew.bat assembleDebug --no-daemon --stacktrace >> "%LOG%" 2>&1
set "RC=%ERRORLEVEL%"
popd
if not "%RC%"=="0" goto fail

copy /Y "%WORK%\app\build\outputs\apk\debug\app-debug.apk" "%SRC%\Duaa100.apk" >nul
if not exist "%SRC%\Duaa100.apk" goto fail
echo BUILD OK >> "%LOG%"
echo.
echo  ==============================================
echo     تم بنجاح! الملف جاهز: Duaa100.apk
echo  ==============================================
echo.
pause
exit /b 0

:fail
echo BUILD FAILED >> "%LOG%"
echo.
echo  حصلت مشكلة في البناء. التفاصيل في build_log.txt
echo  ارجع لـ Claude وقول ليهو: "شوف اللوق"
echo.
pause
exit /b 1
