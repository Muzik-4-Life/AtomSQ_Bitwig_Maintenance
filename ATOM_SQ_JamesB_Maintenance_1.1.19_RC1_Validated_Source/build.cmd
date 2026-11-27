@echo off
setlocal
REM Source-only build for Windows; JDK 17+ required, no Maven/Python required.
if "%BITWIG_API_JAR%"=="" (
  echo Set BITWIG_API_JAR to the full path of extension-api-25.jar
  exit /b 1
)
if not exist "%BITWIG_API_JAR%" (
  echo Cannot find API library: %BITWIG_API_JAR%
  exit /b 1
)
set "ROOT=%~dp0"
if exist "%ROOT%build" rmdir /s /q "%ROOT%build"
if exist "%ROOT%dist" rmdir /s /q "%ROOT%dist"
mkdir "%ROOT%build\classes"
mkdir "%ROOT%build\test-classes"
mkdir "%ROOT%dist"
(for /r "%ROOT%src\main\java" %%F in (*.java) do @echo "%%~fF") > "%ROOT%build\sources.txt"
javac --release 17 -encoding UTF-8 -cp "%BITWIG_API_JAR%" -d "%ROOT%build\classes" @"%ROOT%build\sources.txt"
if errorlevel 1 exit /b 1
xcopy /E /I /Q /Y "%ROOT%src\main\resources" "%ROOT%build\classes" >nul
mkdir "%ROOT%build\classes\META-INF\licenses"
copy /Y "%ROOT%LICENSE.md" "%ROOT%build\classes\META-INF\licenses\GPL-3.0.txt" >nul
copy /Y "%ROOT%src\main\java\com\bitwig\extensions\LICENSE" "%ROOT%build\classes\META-INF\licenses\Bitwig-Framework-MIT.txt" >nul
echo JamesB-VS GPL-3.0 maintenance candidate 1.1.19-rc1; upstream 850ce138276d5192c8bcaed0a9b4c2424310eb0f. > "%ROOT%build\classes\META-INF\BUILD-NOTICE.txt"
jar --create --file "%ROOT%dist\AtomSQ_JamesB_Maintenance_1.1.19.bwextension" -C "%ROOT%build\classes" .
if errorlevel 1 exit /b 1
(for /r "%ROOT%tests" %%F in (*.java) do @echo "%%~fF") > "%ROOT%build\tests.txt"
javac --release 17 -encoding UTF-8 -cp "%BITWIG_API_JAR%;%ROOT%dist\AtomSQ_JamesB_Maintenance_1.1.19.bwextension" -d "%ROOT%build\test-classes" @"%ROOT%build\tests.txt"
if errorlevel 1 exit /b 1
java -Xverify:all -cp "%BITWIG_API_JAR%;%ROOT%dist\AtomSQ_JamesB_Maintenance_1.1.19.bwextension;%ROOT%build\test-classes" com.presonus.compat.SourceRegression
if errorlevel 1 exit /b 1
java -Xverify:all -cp "%BITWIG_API_JAR%;%ROOT%dist\AtomSQ_JamesB_Maintenance_1.1.19.bwextension;%ROOT%build\test-classes" com.presonus.compat.Smoke118
if errorlevel 1 exit /b 1
echo Source-only build passed. Preview extension in dist\
