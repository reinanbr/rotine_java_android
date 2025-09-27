#!/bin/bash

# Script completo para build, instalação e teste do Rotine
# Execute: chmod +x build-install-test.sh && ./build-install-test.sh

echo "🚀 Rotine - Build, Install & Test Script"
echo "========================================="

# Verificar se estamos no diretório correto
if [ ! -f "gradlew" ]; then
    echo "❌ Erro: Execute o script na raiz do projeto (onde está o gradlew)"
    exit 1
fi

# Verificar se ADB está disponível
if ! command -v adb &> /dev/null; then
    echo "❌ ADB não encontrado. Instale o Android SDK Platform Tools."
    echo "   Download: https://developer.android.com/studio/releases/platform-tools"
    exit 1
fi

# Verificar dispositivos conectados
echo "📱 Verificando dispositivos conectados..."
DEVICES=$(adb devices | grep -v "List of devices" | grep "device$" | wc -l)
if [ $DEVICES -eq 0 ]; then
    echo "❌ Nenhum dispositivo Android conectado!"
    echo "   1. Conecte seu dispositivo via USB"
    echo "   2. Ative 'Depuração USB' nas Opções do Desenvolvedor"
    echo "   3. Autorize o computador no dispositivo"
    exit 1
else
    echo "✅ $DEVICES dispositivo(s) encontrado(s):"
    adb devices | grep "device$"
fi

# 1. LIMPAR PROJETO
echo ""
echo "🧹 Limpando projeto..."
./gradlew clean

# 2. GERAR APK DEBUG
echo ""
echo "🔨 Gerando APK Debug..."
./gradlew assembleDebug

# Verificar se o APK foi gerado
APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
if [ ! -f "$APK_PATH" ]; then
    echo "❌ Erro: APK não foi gerado!"
    echo "   Verifique os erros de compilação acima."
    exit 1
fi

echo "✅ APK gerado com sucesso!"
APK_SIZE=$(du -h "$APK_PATH" | cut -f1)
echo "   📦 Arquivo: $APK_PATH ($APK_SIZE)"

# 3. INSTALAR NO DISPOSITIVO
echo ""
echo "📲 Instalando APK no dispositivo..."
adb install -r "$APK_PATH"

if [ $? -eq 0 ]; then
    echo "✅ Aplicativo instalado com sucesso!"
else
    echo "❌ Erro na instalação!"
    echo "   Tente desinstalar a versão anterior:"
    echo "   adb uninstall com.example.rotine"
    exit 1
fi

# 4. INICIAR APLICATIVO
echo ""
echo "🚀 Iniciando aplicativo..."
adb shell am start -n com.example.rotine/.ui.activities.MainActivity

# 5. COMANDOS DE TESTE
echo ""
echo "🧪 COMANDOS PARA TESTE:"
echo "======================"
echo ""
echo "📋 Logs do aplicativo:"
echo "   adb logcat | grep Rotine"
echo ""
echo "🔍 Logs detalhados (Room, notificações):"
echo "   adb logcat | grep -E '(Rotine|Room|AlarmManager|NotificationManager)'"
echo ""
echo "📊 Informações do app instalado:"
echo "   adb shell pm dump com.example.rotine | grep -A 5 -B 5 version"
echo ""
echo "🗂️ Listar dados do app (precisa root):"
echo "   adb shell run-as com.example.rotine ls -la databases/"
echo ""
echo "🔄 Reinstalar (se necessário):"
echo "   adb uninstall com.example.rotine && adb install $APK_PATH"
echo ""
echo "📱 Abrir novamente:"
echo "   adb shell am start -n com.example.rotine/.ui.activities.MainActivity"
echo ""

# 6. TESTES AUTOMÁTICOS BÁSICOS
echo "🤖 Executando testes automáticos básicos..."
echo ""

# Verificar se o app está instalado
echo "✓ Verificando instalação..."
PACKAGE_INFO=$(adb shell pm list packages | grep com.example.rotine)
if [ -z "$PACKAGE_INFO" ]; then
    echo "❌ Aplicativo não está instalado!"
else
    echo "✅ Aplicativo instalado: $PACKAGE_INFO"
fi

# Verificar permissões
echo ""
echo "✓ Verificando permissões concedidas..."
adb shell dumpsys package com.example.rotine | grep -A 20 "requested permissions:" | head -25

echo ""
echo "🎉 SETUP COMPLETO!"
echo "=================="
echo ""
echo "O aplicativo Rotine foi compilado, instalado e está pronto para teste!"
echo ""
echo "💡 DICAS DE TESTE:"
echo "• Crie algumas rotinas de teste"
echo "• Configure horários próximos para testar notificações"
echo "• Teste filtros por dia da semana"
echo "• Verifique as estatísticas após marcar rotinas"
echo "• Teste swipe para deletar"
echo ""
echo "📱 O aplicativo já foi iniciado no seu dispositivo!"
