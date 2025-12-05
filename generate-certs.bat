@echo off
setlocal enabledelayedexpansion

echo 🔐 Generating certificates for Server and Client...

mkdir certificates 2>nul
cd certificates

del *.p12 *.jks *.pem *.crt *.key *.csr *.srl 2>nul

echo 📜 Generating Root CA...
openssl genrsa -out ca.key 4096
openssl req -new -x509 -days 3650 -key ca.key -out ca.crt -subj "/C=US/ST=California/L=San Francisco/O=Certificate Auth System/CN=Root CA" -addext "basicConstraints=critical,CA:TRUE" -addext "keyUsage=critical,keyCertSign,cRLSign" -addext "subjectKeyIdentifier=hash"

echo 🖥️  Generating Server Certificate...
openssl genrsa -out server.key 4096
openssl req -new -key server.key -out server.csr -subj "/C=US/ST=California/L=San Francisco/O=Certificate Auth System/CN=auth-server.local" -addext "subjectAltName=DNS:localhost,DNS:server.local,IP:127.0.0.1"

(
echo authorityKeyIdentifier=keyid,issuer
echo basicConstraints=CA:FALSE
echo keyUsage=digitalSignature,keyEncipherment
echo extendedKeyUsage=serverAuth
echo subjectAltName=DNS:localhost,DNS:server.local,IP:127.0.0.1
echo subjectKeyIdentifier=hash
) > server.ext

openssl x509 -req -days 365 -in server.csr -CA ca.crt -CAkey ca.key -CAcreateserial -out server.crt -extfile server.ext

echo 👤 Generating Client Certificates...

(
echo authorityKeyIdentifier=keyid,issuer
echo basicConstraints=CA:FALSE
echo keyUsage=digitalSignature,keyEncipherment
echo extendedKeyUsage=clientAuth
echo subjectKeyIdentifier=hash
) > client.ext

openssl genrsa -out user.key 4096
openssl req -new -key user.key -out user.csr -subj "/C=US/ST=California/L=San Francisco/O=Certificate Auth System/CN=user@example.com"
openssl x509 -req -days 365 -in user.csr -CA ca.crt -CAkey ca.key -CAcreateserial -out user.crt -extfile client.ext

openssl genrsa -out admin.key 4096
openssl req -new -key admin.key -out admin.csr -subj "/C=US/ST=California/L=San Francisco/O=Certificate Auth System/CN=admin@example.com"
openssl x509 -req -days 365 -in admin.csr -CA ca.crt -CAkey ca.key -CAcreateserial -out admin.crt -extfile client.ext

openssl genrsa -out service.key 4096
openssl req -new -key service.key -out service.csr -subj "/C=US/ST=California/L=San Francisco/O=Certificate Auth System/CN=service-account"
openssl x509 -req -days 365 -in service.csr -CA ca.crt -CAkey ca.key -CAcreateserial -out service.crt -extfile client.ext

openssl genrsa -out invalid.key 4096
openssl req -new -x509 -days 365 -key invalid.key -out invalid.crt -subj "/C=US/ST=California/L=San Francisco/O=Certificate Auth System/CN=invalid@example.com"

echo 📦 Creating PKCS12 keystores...
openssl pkcs12 -export -in server.crt -inkey server.key -out server.p12 -name server -CAfile ca.crt -caname root -chain -passout pass:changeit
openssl pkcs12 -export -in user.crt -inkey user.key -out user.p12 -name user -CAfile ca.crt -caname root -chain -passout pass:changeit
openssl pkcs12 -export -in admin.crt -inkey admin.key -out admin.p12 -name admin -CAfile ca.crt -caname root -chain -passout pass:changeit
openssl pkcs12 -export -in service.crt -inkey service.key -out service.p12 -name service -CAfile ca.crt -caname root -chain -passout pass:changeit
openssl pkcs12 -export -in invalid.crt -inkey invalid.key -out invalid.p12 -name invalid -passout pass:changeit

echo 🤝 Creating truststores...
keytool -import -trustcacerts -alias root -file ca.crt -keystore server-truststore.jks -storetype JKS -storepass changeit -keypass changeit -noprompt
keytool -import -trustcacerts -alias root -file ca.crt -keystore client-truststore.jks -storetype JKS -storepass changeit -keypass changeit -noprompt

echo 🔧 Creating PEM files for testing...
copy /b user.crt + user.key user.pem >nul
copy /b admin.crt + admin.key admin.pem >nul
copy /b service.crt + service.key service.pem >nul
copy /b invalid.crt + invalid.key invalid.pem >nul
copy ca.crt ca.pem >nul

copy /b user.crt + ca.crt user-chain.pem >nul
copy /b admin.crt + ca.crt admin-chain.pem >nul
copy /b service.crt + ca.crt service-chain.pem >nul

echo 📁 Copying certificates to projects...
mkdir ..\server\src\main\resources\certs 2>nul
mkdir ..\client\src\main\resources\certs 2>nul

copy server.p12 ..\server\src\main\resources\certs\
copy server-truststore.jks ..\server\src\main\resources\certs\
copy ca.pem ..\server\src\main\resources\certs\

copy user.p12 ..\client\src\main\resources\certs\
copy admin.p12 ..\client\src\main\resources\certs\
copy service.p12 ..\client\src\main\resources\certs\
copy invalid.p12 ..\client\src\main\resources\certs\
copy client-truststore.jks ..\client\src\main\resources\certs\
copy ca.pem ..\client\src\main\resources\certs\

echo 🧹 Cleaning up intermediate files...
del *.csr *.ext *.srl *.key *.crt 2>nul

echo.
echo ✅ CERTIFICATE GENERATION COMPLETE!
echo.
echo 📋 Summary:
echo    Root CA: ca.pem
echo    Server: server.p12, server-truststore.jks
echo    Clients: user.p12, admin.p12, service.p12, invalid.p12
echo    Truststores: client-truststore.jks
echo.
echo 🚀 Next Steps:
echo    1. Build server: cd server && mvn spring-boot:run
echo    2. Build client: cd client && mvn spring-boot:run