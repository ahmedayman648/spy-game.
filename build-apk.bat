@echo off
rem Builds spy-game.apk (Windows). Needs: Node.js + Android Studio (installed once) + internet for first build.
setlocal
cd /d "%~dp0"
echo [1/5] npm install
call npm install || goto :err
if not exist android (
  echo [2/5] adding android platform
  call npx cap add android || goto :err
)
echo [3/5] copying native LAN plugin + landscape lock
set PKG=android\app\src\main\java\com\spy\game
copy /Y native\LanPlugin.java %PKG%\ >nul
copy /Y native\MainActivity.java %PKG%\ >nul
powershell -NoProfile -Command "$p='android\app\src\main\AndroidManifest.xml';$t=Get-Content $p -Raw;if($t -notmatch 'sensorLandscape'){$t=$t -replace '<activity','<activity android:screenOrientation=''sensorLandscape''';Set-Content $p $t -NoNewline}"
echo [4/5] sync
call npx cap sync || goto :err
if exist "%ProgramFiles%\Android\Android Studio\jbr" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
if not defined ANDROID_HOME set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
> android\local.properties echo sdk.dir=%ANDROID_HOME:\=\\%
echo [5/5] building APK (first time takes several minutes)
cd android
call gradlew.bat assembleDebug || goto :err
cd ..
copy /Y android\app\build\outputs\apk\debug\app-debug.apk spy-game.apk >nul
echo.
echo DONE: spy-game.apk is in this folder. Send it to your friends and install it.
pause
exit /b 0
:err
echo.
echo FAILED. Copy the red error text above and send it to Claude.
pause
exit /b 1
