@echo off
set JAVA_HOME=C:\Program Files\Java\jdk-17
set ANDROID_SDK_ROOT=C:\Users\1\AppData\Local\Android\Sdk
set PATH=%JAVA_HOME%\bin;%PATH%
set ANDROID_JLINK_DISABLE=true

echo Building with JDK 17: %JAVA_HOME%
echo Android SDK: %ANDROID_SDK_ROOT%

REM Копируем настройки без jlink
copy /Y gradle-android.properties gradle.properties

call gradlew.bat clean --no-daemon -Dorg.gradle.java.home="%JAVA_HOME%" -Pandroid.jlink.disable=true

echo Собираем приложение...
call gradlew.bat --no-daemon -Dorg.gradle.java.home="%JAVA_HOME%" -Pandroid.jlink.disable=true assembleDebug %*

echo Готово! 