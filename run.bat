@echo off
set JAVA_HOME=C:\Program Files\Java\jdk-17
set ANDROID_SDK_ROOT=C:\Users\1\AppData\Local\Android\Sdk
set PATH=%JAVA_HOME%\bin;%ANDROID_SDK_ROOT%\platform-tools;%PATH%
set JAVA_TOOLS_OPTIONS=--add-opens=java.base/java.util=ALL-UNNAMED --add-opens=java.base/java.lang=ALL-UNNAMED --add-opens=java.base/java.lang.invoke=ALL-UNNAMED --add-opens=java.base/java.util.concurrent.atomic=ALL-UNNAMED --add-opens=java.prefs/java.util.prefs=ALL-UNNAMED

echo Building and installing app using JDK 17: %JAVA_HOME%
echo Android SDK: %ANDROID_SDK_ROOT%

call gradlew.bat --no-daemon installDebug %*

echo Launching app...
adb shell am start -n com.example.marketapp/com.example.marketapp.MainActivity 