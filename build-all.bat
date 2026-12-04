@echo off
rem Builds every jar into dist\ . Needs Gradle 9.6+ (or run "gradle wrapper" once).
set G=gradle
if exist gradlew.bat set G=gradlew.bat
if not exist dist mkdir dist
call %G% :fabric:build -Ploader=fabric -PfabricFamily=1.21.11 || exit /b 1
copy /y fabric\build\libs\echotiers-fabric-mc1.21.11-1.0.0.jar dist\
call %G% :fabric:build -Ploader=fabric -PfabricFamily=26 || exit /b 1
copy /y fabric\build\libs\echotiers-fabric-mc26.1-26.3-1.0.0.jar dist\
for %%V in (1.21.11 26.1.2 26.2 26.3) do (
  call %G% :neoforge:build -Ploader=neoforge -Pmc=%%V || exit /b 1
  copy /y neoforge\build\libs\echotiers-neoforge-mc%%V-1.0.0.jar dist\
)
dir dist
