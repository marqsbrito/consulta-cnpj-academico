@echo off
cd /d "%~dp0"
set "MAVEN=C:\Ferramentas\apache-maven-3.10.2-bin\apache-maven-3.10.2\bin\mvn.cmd"
if not exist "%MAVEN%" set "MAVEN=mvn.cmd"
echo Iniciando cliente DIRPAP...
call "%MAVEN%" compile exec:java "-Dexec.mainClass=br.dirpap.ClienteTerminal"
pause
