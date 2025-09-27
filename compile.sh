#!/bin/bash

# Script para compilar o projeto Rotine
# Execute: chmod +x compile.sh && ./compile.sh

echo "🚀 Compilando projeto Rotine..."

# Verificar se o Gradle está instalado
if ! command -v gradle &> /dev/null; then
    echo "❌ Gradle não encontrado. Instalando via wrapper..."
    ./gradlew --version
else
    echo "✅ Gradle encontrado: $(gradle --version | head -n 1)"
fi

# Limpar projeto
echo "🧹 Limpando projeto..."
./gradlew clean

# Compilar projeto
echo "🔨 Compilando..."
./gradlew assembleDebug

# Verificar se a compilação foi bem-sucedida
if [ $? -eq 0 ]; then
    echo "✅ Compilação concluída com sucesso!"
    echo "📱 APK gerado em: app/build/outputs/apk/debug/"
    echo ""
    echo "Para instalar no dispositivo:"
    echo "adb install app/build/outputs/apk/debug/app-debug.apk"
else
    echo "❌ Erro na compilação!"
    exit 1
fi
