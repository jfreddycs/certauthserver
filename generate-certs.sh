#!/bin/bash
set -e

echo "🔐 Generating certificates for Server and Client..."

# Create certificate directory
mkdir -p certificates
cd certificates

# Clean up any existing files
rm -f *.p12 *.jks *.pem *.crt *.key *.csr *.srl

# 1. Generate Root CA
echo "📜 Generating Root CA..."
openssl genrsa -out ca.key 4096
openssl req -new -x509 -days 3650 -key ca.key -out ca.crt \
  -subj "/C=US/ST=California/L=San Francisco/O=Certificate Auth System/CN=Root CA" \
  -addext "basicConstraints=critical,CA:TRUE" \
  -addext "keyUsage=critical,keyCertSign,cRLSign" \
  -addext "subjectKeyIdentifier=hash"

# 2. Generate Server Certificate
echo "🖥️  Generating Server Certificate..."
openssl genrsa -out server.key 4096
openssl req -new -key server.key -out server.csr \
  -subj "/C=US/ST=California/L=San Francisco/O=Certificate Auth System/CN=auth-server.local" \
  -addext "subjectAltName=DNS:localhost,DNS:auth-server.local,IP:127.0.0.1"

cat > server.ext << EOF
authorityKeyIdentifier=keyid,issuer
basicConstraints=CA:FALSE
keyUsage=digitalSignature,keyEncipherment
extendedKeyUsage=serverAuth
subjectAltName=DNS:localhost,DNS:auth-server.local,IP:127.0.0.1
subjectKeyIdentifier=hash
EOF

openssl x509 -req -days 365 -in server.csr -CA ca.crt -CAkey ca.key \
  -CAcreateserial -out server.crt -extfile server.ext

# 3. Generate Client Certificates
echo "👤 Generating Client Certificates..."

cat > client.ext << EOF
authorityKeyIdentifier=keyid,issuer
basicConstraints=CA:FALSE
keyUsage=digitalSignature,keyEncipherment
extendedKeyUsage=clientAuth
subjectKeyIdentifier=hash
EOF

# User Certificate
openssl genrsa -out user.key 4096
openssl req -new -key user.key -out user.csr \
  -subj "/C=US/ST=California/L=San Francisco/O=Certificate Auth System/CN=user@example.com"
openssl x509 -req -days 365 -in user.csr -CA ca.crt -CAkey ca.key \
  -CAcreateserial -out user.crt -extfile client.ext

# Admin Certificate
openssl genrsa -out admin.key 4096
openssl req -new -key admin.key -out admin.csr \
  -subj "/C=US/ST=California/L=San Francisco/O=Certificate Auth System/CN=admin@example.com"
openssl x509 -req -days 365 -in admin.csr -CA ca.crt -CAkey ca.key \
  -CAcreateserial -out admin.crt -extfile client.ext

# Service Certificate
openssl genrsa -out service.key 4096
openssl req -new -key service.key -out service.csr \
  -subj "/C=US/ST=California/L=San Francisco/O=Certificate Auth System/CN=service-account"
openssl x509 -req -days 365 -in service.csr -CA ca.crt -CAkey ca.key \
  -CAcreateserial -out service.crt -extfile client.ext

# Invalid Certificate (self-signed, not by CA)
openssl genrsa -out invalid.key 4096
openssl req -new -x509 -days 365 -key invalid.key -out invalid.crt \
  -subj "/C=US/ST=California/L=San Francisco/O=Certificate Auth System/CN=invalid@example.com"

# 4. Create PKCS12 Keystores with Certificate Chain
echo "📦 Creating PKCS12 keystores..."

# Server keystore
openssl pkcs12 -export \
  -in server.crt -inkey server.key \
  -out server.p12 -name server \
  -CAfile ca.crt -caname root \
  -chain -passout pass:changeit

# Client keystores
openssl pkcs12 -export \
  -in user.crt -inkey user.key \
  -out user.p12 -name user \
  -CAfile ca.crt -caname root \
  -chain -passout pass:changeit

openssl pkcs12 -export \
  -in admin.crt -inkey admin.key \
  -out admin.p12 -name admin \
  -CAfile ca.crt -caname root \
  -chain -passout pass:changeit

openssl pkcs12 -export \
  -in service.crt -inkey service.key \
  -out service.p12 -name service \
  -CAfile ca.crt -caname root \
  -chain -passout pass:changeit

openssl pkcs12 -export \
  -in invalid.crt -inkey invalid.key \
  -out invalid.p12 -name invalid \
  -passout pass:changeit

# 5. Create Truststores
echo "🤝 Creating truststores..."

# Server truststore (trusts CA)
keytool -import -trustcacerts -alias root \
  -file ca.crt \
  -keystore server-truststore.jks \
  -storetype JKS \
  -storepass changeit -keypass changeit -noprompt

# Client truststore (trusts CA)
keytool -import -trustcacerts -alias root \
  -file ca.crt \
  -keystore client-truststore.jks \
  -storetype JKS \
  -storepass changeit -keypass changeit -noprompt

# 6. Create PEM files for curl testing
echo "🔧 Creating PEM files for testing..."
cat user.crt user.key > user.pem
cat admin.crt admin.key > admin.pem
cat service.crt service.key > service.pem
cat invalid.crt invalid.key > invalid.pem
cp ca.crt ca.pem

# Create certificate chain files
cat user.crt ca.crt > user-chain.pem
cat admin.crt ca.crt > admin-chain.pem
cat service.crt ca.crt > service-chain.pem

# 7. Copy certificates to projects
echo "📁 Copying certificates to projects..."

# Create directories
mkdir -p ../server/src/main/resources/certs
mkdir -p ../client/src/main/resources/certs

# Copy to server
cp server.p12 server-truststore.jks ca.pem ../server/src/main/resources/certs/

# Copy to client
cp user.p12 admin.p12 service.p12 invalid.p12 client-truststore.jks ca.pem ../client/src/main/resources/certs/

# 8. Generate verification report
echo "📊 Generating verification report..."
cat > VERIFICATION.md << EOF
# Certificate Verification Report

## Generated Certificates

### Root CA
- **File:** ca.crt
- **Subject:** CN=Root CA, O=Certificate Auth System, L=San Francisco, ST=California, C=US
- **Type:** Self-signed Root Certificate Authority
- **Validity:** 10 years

### Server Certificate
- **File:** server.p12
- **Subject:** CN=auth-server.local
- **SAN:** localhost, auth-server.local, 127.0.0.1
- **Purpose:** Server Authentication
- **Key Usage:** Digital Signature, Key Encipherment

### Client Certificates
1. **User Certificate (user.p12)**
   - Subject: CN=user@example.com
   - Purpose: Client Authentication
   - Roles: USER, READER

2. **Admin Certificate (admin.p12)**
   - Subject: CN=admin@example.com
   - Purpose: Client Authentication
   - Roles: ADMIN, USER, READER

3. **Service Certificate (service.p12)**
   - Subject: CN=service-account
   - Purpose: Client Authentication
   - Roles: SERVICE

4. **Invalid Certificate (invalid.p12)**
   - Subject: CN=invalid@example.com
   - Issue: Self-signed, not signed by CA
   - Purpose: Testing invalid certificates

## Truststores
- **Server Truststore:** server-truststore.jks (contains Root CA)
- **Client Truststore:** client-truststore.jks (contains Root CA)

## Testing Commands

### Test with curl:
\`\`\`bash
# Test with user certificate
curl -k --cert-type PEM --cert user.pem --key user.pem https://localhost:8443/api/auth/me

# Test with admin certificate
curl -k --cert-type PEM --cert admin.pem --key admin.pem https://localhost:8443/api/admin/dashboard

# Test with invalid certificate (should fail)
curl -k --cert-type PEM --cert invalid.pem --key invalid.pem https://localhost:8443/api/auth/me
\`\`\`

## Project Structure
- **Server:** Runs on https://localhost:8443
- **Client:** Runs on http://localhost:8080
- **Management:** http://localhost:8444 (server management endpoints)

## Security Notes
1. All certificates are generated with 4096-bit RSA keys
2. Certificate chains are properly included in PKCS12 files
3. Client authentication is required for all secure endpoints
4. Role-based access control is implemented
5. Invalid certificates are provided for testing failure scenarios
EOF

# 9. Cleanup intermediate files
echo "🧹 Cleaning up intermediate files..."
rm -f *.csr *.ext *.srl *.key *.crt

echo ""
echo "✅ CERTIFICATE GENERATION COMPLETE!"
echo ""
echo "📋 Summary:"
echo "   Root CA: ca.pem"
echo "   Server: server.p12, server-truststore.jks"
echo "   Clients: user.p12, admin.p12, service.p12, invalid.p12"
echo "   Truststores: client-truststore.jks"
echo ""
echo "🚀 Next Steps:"
echo "   1. Build server: cd server && mvn spring-boot:run"
echo "   2. Build client: cd client && mvn spring-boot:run"
echo "   3. Test with curl commands above"
echo ""
echo "📄 See VERIFICATION.md for detailed information"