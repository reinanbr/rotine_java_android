#!/bin/bash

# Script para gerar APK de Release (assinado para produção)
# Execute: chmod +x build-release.sh && ./build-release.sh

echo "🏭 Gerando APK de Release"
echo "========================="

# Verificar se estamos no diretório correto
if [ ! -f "gradlew" ]; then
    echo "❌ Erro: Execute o script na raiz do projeto"
    exit 1
fi

echo "🔧 Configurações de Release:"
echo ""

# Verificar se existe keystore
KEYSTORE_FILE="app/rotine-release-key.jks"
if [ ! -f "$KEYSTORE_FILE" ]; then
    echo "🔑 Criando keystore para assinatura..."
    
    # Criar keystore
    keytool -genkey -v -keystore "$KEYSTORE_FILE" \
            -alias rotine-key \
            -keyalg RSA \
            -keysize 2048 \
            -validity 10000 \
            -dname "CN=Rotine App, OU=Development, O=MyCompany, L=City, S=State, C=BR" \
            -storepass rotine123 \
            -keypass rotine123
    
    if [ $? -eq 0 ]; then
        echo "✅ Keystore criado: $KEYSTORE_FILE"
    else
        echo "❌ Erro ao criar keystore!"
        exit 1
    fi
else
    echo "✅ Keystore encontrado: $KEYSTORE_FILE"
fi

# Criar arquivo de configuração de assinatura se não existir
SIGNING_CONFIG="app/signing.properties"
if [ ! -f "$SIGNING_CONFIG" ]; then
    echo "📝 Criando configuração de assinatura..."
    cat > "$SIGNING_CONFIG" << EOF
# Configurações de assinatura do APK Release
storeFile=rotine-release-key.jks
storePassword=rotine123
keyAlias=rotine-key
keyPassword=rotine123
EOF
    echo "✅ Arquivo criado: $SIGNING_CONFIG"
fi

# Limpar projeto
echo ""
echo "🧹 Limpando projeto..."
./gradlew clean

# Gerar APK Release
echo ""
echo "🔨 Gerando APK Release (assinado)..."
./gradlew assembleRelease

# Verificar se foi gerado
APK_RELEASE="app/build/outputs/apk/release/app-release.apk"
if [ -f "$APK_RELEASE" ]; then
    APK_SIZE=$(du -h "$APK_RELEASE" | cut -f1)
    echo ""
    echo "✅ APK Release gerado com sucesso!"
    echo "   📦 Arquivo: $APK_RELEASE ($APK_SIZE)"
    echo ""
    
    # Informações do APK
    echo "📋 Informações do APK:"
    aapt dump badging "$APK_RELEASE" | grep -E "(package:|application-label:|sdkVersion:|targetSdkVersion:)"
    
else
    echo "❌ Erro: APK Release não foi gerado!"
    exit 1
fi

# Gerar APK Bundle (AAB) para Play Store
echo ""
echo "📦 Gerando Android App Bundle (AAB) para Play Store..."
./gradlew bundleRelease

AAB_FILE="app/build/outputs/bundle/release/app-release.aab"
if [ -f "$AAB_FILE" ]; then
    AAB_SIZE=$(du -h "$AAB_FILE" | cut -f1)
    echo "✅ AAB gerado: $AAB_FILE ($AAB_SIZE)"
else
    echo "⚠️  AAB não foi gerado (normal se não configurado)"
fi

echo ""
echo "🎉 BUILD RELEASE CONCLUÍDO!"
echo "=========================="
echo ""
echo "📱 Arquivos gerados:"
echo "   • APK Release: $APK_RELEASE"
[ -f "$AAB_FILE" ] && echo "   • AAB Bundle:  $AAB_FILE"
echo ""
echo "🔐 Configurações de segurança:"
echo "   • Keystore: $KEYSTORE_FILE"
echo "   • Config:   $SIGNING_CONFIG"
echo ""
echo "📋 Próximos passos:"
echo "   • Teste o APK Release antes de publicar"
echo "   • Upload o AAB para o Google Play Console"
echo "   • Configure a descrição da store"
echo ""
echo "💡 Instalar APK Release:"
echo "   adb install $APK_RELEASE"
