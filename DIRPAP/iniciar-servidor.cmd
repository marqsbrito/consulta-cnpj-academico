@echo off
setlocal
cd /d "%~dp0"
set "MAVEN=C:\Ferramentas\apache-maven-3.10.2-bin\apache-maven-3.10.2\bin\mvn.cmd"
if not exist "%MAVEN%" set "MAVEN=mvn.cmd"
if not exist "certs\dirpap-local.p12" (
    echo Certificado ausente. Execute configurar-certificado.cmd.
    pause
    exit /b 1
)
echo Iniciando servidor HTTPS do DIRPAP.
echo A senha sera solicitada sem aparecer na tela.
powershell -NoProfile -Command "$s=Read-Host 'Senha do certificado' -AsSecureString; $p=[Runtime.InteropServices.Marshal]::SecureStringToBSTR($s); try { $env:DIRPAP_KEYSTORE_PASSWORD=[Runtime.InteropServices.Marshal]::PtrToStringBSTR($p); & $env:MAVEN compile exec:java '-Dexec.mainClass=br.dirpap.Servidor' } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($p); Remove-Item Env:\DIRPAP_KEYSTORE_PASSWORD -ErrorAction SilentlyContinue }"
pause
