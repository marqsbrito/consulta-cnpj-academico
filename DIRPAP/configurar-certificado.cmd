@echo off
setlocal
cd /d "%~dp0"
if not exist "certs" mkdir "certs"
if exist "certs\dirpap-local.p12" (
    echo Ja existe um certificado. Nao sera substituido.
    if not exist "certs\dirpap-local.cer" (
        echo Falta o certificado publico. Use o keytool para exportar o existente.
    )
    pause
    exit /b 0
)
echo Vamos gerar um certificado local para proteger os PDFs com HTTPS.
echo Escolha uma senha de pelo menos 6 caracteres. Guarde essa senha.
echo O keytool perguntara a senha; ela nao aparece enquanto voce digita.
keytool -genkeypair -alias dirpap-local -keyalg RSA -keysize 3072 -sigalg SHA256withRSA -validity 90 -storetype PKCS12 -keystore "certs\dirpap-local.p12" -dname "CN=localhost,OU=DIRPAP,O=Projeto Academico,C=BR" -ext "SAN=DNS:localhost,IP:127.0.0.1"
if errorlevel 1 (
    echo Erro ao gerar certificado.
    pause
    exit /b 1
)
echo Agora digite a MESMA senha para exportar somente a parte publica.
keytool -exportcert -alias dirpap-local -keystore "certs\dirpap-local.p12" -rfc -file "certs\dirpap-local.cer"
if errorlevel 1 (
    echo Erro ao exportar a parte publica. Nao apague o arquivo P12.
    pause
    exit /b 1
)
echo Certificado HTTPS criado com sucesso.
pause
