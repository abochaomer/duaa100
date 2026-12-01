@echo off
chcp 65001 >nul
setlocal EnableExtensions
title نسخة المتجر - تطبيق ١٠٠ دعاء

set "SRC=%~dp0"
if "%SRC:~-1%"=="\" set "SRC=%SRC:~0,-1%"
set "LOG=%SRC%\build_release_log.txt"
set "WORK=%LOCALAPPDATA%\duaa100_build"
set "TOOLS=%LOCALAPPDATA%\duaa100_tools"
set "KEYDIR=%USERPROFILE%\duaa100_keys"
set "KS=%KEYDIR%\duaa100-upload.jks"

echo ===== Duaa100 release build %DATE% %TIME% ===== > "%LOG%"

rem ---------- الأدوات (لازم يكون build_apk.bat اشتغل مرة قبل كده) ----------
set "JAVA_HOME="
for %%P in ("%TOOLS%\jdk" "%ProgramFiles%\Android\Android Studio\jbr" "%LOCALAPPDATA%\Programs\Android Studio\jbr") do (
    if not defined JAVA_HOME if exist "%%~P\bin\java.exe" set "JAVA_HOME=%%~P"
)
set "SDK="
for %%P in ("%TOOLS%\sdk" "%LOCALAPPDATA%\Android\Sdk") do (
    if not defined SDK if exist "%%~P\platforms" set "SDK=%%~P"
)
if not defined JAVA_HOME goto notools
if not defined SDK goto notools
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo.
echo  ==================================================
echo     نسخة المتجر الموقّعة - تطبيق ١٠٠ دعاء
echo  ==================================================
echo.

rem ---------- 1) مفتاح التوقيع ----------
if exist "%KS%" (
    echo  [1/3] مفتاح التوقيع موجود: %KS%
    goto havekey
)
if not exist "%KEYDIR%" mkdir "%KEYDIR%"
echo  [1/3] إنشاء مفتاح التوقيع لأول مرة
echo.
echo  حيسألك أسئلة بالإنجليزي، جاوب كده:
echo    Enter keystore password ......... كلمة سر قوية: حروف إنجليزية وأرقام فقط
echo    Re-enter new password ........... نفس كلمة السر
echo    first and last name ............. Omer Osman
echo    organizational unit ............. اضغط Enter
echo    organization .................... اضغط Enter
echo    City or Locality ................ Buraidah
echo    State or Province ............... Qassim
echo    two-letter country code ......... SA
echo    Is ... correct? ................. yes
echo.
echo  مهم جدًا: احفظ كلمة السر في مكان آمن. لو ضاعت ما بتقدر تحدّث التطبيق أبدًا.
echo.
"%JAVA_HOME%\bin\keytool.exe" -genkeypair -v -storetype PKCS12 -keystore "%KS%" -alias duaa100 -keyalg RSA -keysize 2048 -validity 10000
if not exist "%KS%" (
    echo ERROR: keystore not created >> "%LOG%"
    goto fail
)
rem نسخة احتياطية من المفتاح جنب المشروع
if not exist "%SRC%\..\مفتاح_التوقيع" mkdir "%SRC%\..\مفتاح_التوقيع"
copy /Y "%KS%" "%SRC%\..\مفتاح_التوقيع\duaa100-upload.jks" >nul
echo.
echo  تم إنشاء المفتاح، وفي نسخة منه في مجلد "مفتاح_التوقيع".
echo  انسخ المجلد ده كمان على فلاشة أو Google Drive.
echo.

:havekey
rem ---------- 2) كلمة السر (لا تظهر على الشاشة ولا تُحفظ) ----------
echo  [2/3] اكتب كلمة سر المفتاح:
set "DUAA_STORE_PASSWORD="
for /f "usebackq delims=" %%p in (`powershell -NoProfile -Command "$s = Read-Host -AsSecureString '  Password'; [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s))"`) do set "DUAA_STORE_PASSWORD=%%p"
if not defined DUAA_STORE_PASSWORD goto fail
set "DUAA_STORE_FILE=%KS%"
set "DUAA_KEY_ALIAS=duaa100"

rem ---------- 3) البناء ----------
echo  [3/3] بناء نسخة المتجر ... (حوالي ٥ دقائق، لا تقفل النافذة)
robocopy "%SRC%" "%WORK%" /MIR /XD build .gradle .idea /XF build_log.txt build_release_log.txt *.apk *.aab local.properties keystore.properties /NFL /NDL /NJH /NJS /NP >> "%LOG%" 2>&1
set "SDKESC=%SDK:\=\\%"
set "SDKESC=%SDKESC::=\:%"
> "%WORK%\local.properties" echo sdk.dir=%SDKESC%

pushd "%WORK%"
call gradlew.bat bundleRelease assembleRelease --no-daemon --stacktrace >> "%LOG%" 2>&1
set "RC=%ERRORLEVEL%"
popd
set "DUAA_STORE_PASSWORD="
if not "%RC%"=="0" goto fail

copy /Y "%WORK%\app\build\outputs\bundle\release\app-release.aab" "%SRC%\Duaa100-release.aab" >nul
copy /Y "%WORK%\app\build\outputs\apk\release\app-release.apk" "%SRC%\Duaa100-release.apk" >nul
if not exist "%SRC%\Duaa100-release.aab" goto fail
echo BUILD OK >> "%LOG%"
echo.
echo  ==================================================
echo     تم بنجاح!
echo     Duaa100-release.aab  ← ده الملف البترفعه في Play Console
echo     Duaa100-release.apk  ← نسخة موقّعة للتجربة على الجوال
echo  ==================================================
echo.
pause
exit /b 0

:notools
echo ERROR: tools missing, run build_apk.bat first >> "%LOG%"
echo.
echo  شغّل build_apk.bat مرة أولًا عشان ينزّل الأدوات، وبعدين ارجع للملف ده.
echo.
pause
exit /b 1

:fail
set "DUAA_STORE_PASSWORD="
echo BUILD FAILED >> "%LOG%"
echo.
echo  حصلت مشكلة. التفاصيل في build_release_log.txt
echo  لو كلمة السر غلط، شغّل الملف تاني واكتبها صاح.
echo  غير كده ارجع لـ Claude وقول ليهو: "شوف لوق نسخة المتجر"
echo.
pause
exit /b 1
