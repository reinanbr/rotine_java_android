#!/bin/bash

# Script para testes detalhados do aplicativo Rotine
# Execute após instalar: chmod +x test-app.sh && ./test-app.sh

echo "🧪 Rotine - Testes Detalhados"
echo "============================="

PACKAGE="com.example.rotine"
MAIN_ACTIVITY="$PACKAGE/.ui.activities.MainActivity"

# Verificar se o app está instalado
echo "📱 Verificando instalação..."
if ! adb shell pm list packages | grep -q "$PACKAGE"; then
    echo "❌ Aplicativo não está instalado!"
    echo "   Execute primeiro: ./build-install-test.sh"
    exit 1
fi

echo "✅ Aplicativo instalado"

# Função para enviar comandos UI
send_ui_command() {
    local command="$1"
    echo "🖱️  UI: $command"
    adb shell input $command
    sleep 1
}

# Função para capturar screenshot
screenshot() {
    local name="$1"
    local filename="test_screenshots/${name}_$(date +%H%M%S).png"
    mkdir -p test_screenshots
    adb shell screencap -p "/sdcard/rotine_${name}.png"
    adb pull "/sdcard/rotine_${name}.png" "$filename"
    echo "📸 Screenshot salvo: $filename"
}

echo ""
echo "🚀 INICIANDO TESTES AUTOMATIZADOS"
echo "================================"

# 1. Iniciar aplicativo
echo ""
echo "1️⃣  Iniciando aplicativo..."
adb shell am start -n "$MAIN_ACTIVITY"
sleep 3
screenshot "01_app_start"

# 2. Testar navegação entre abas
echo ""
echo "2️⃣  Testando navegação..."
echo "   • Aba Estatísticas"
send_ui_command "tap 400 900"  # Coordenadas aproximadas da aba estatísticas
sleep 2
screenshot "02_statistics_tab"

echo "   • Aba Configurações"
send_ui_command "tap 600 900"  # Coordenadas aproximadas da aba configurações
sleep 2
screenshot "03_settings_tab"

echo "   • Voltar para Rotinas"
send_ui_command "tap 200 900"  # Coordenadas aproximadas da aba rotinas
sleep 2

# 3. Testar adição de rotina
echo ""
echo "3️⃣  Testando adição de rotina..."
echo "   • Clicando no FAB"
send_ui_command "tap 700 800"  # FAB aproximado
sleep 3
screenshot "04_add_routine"

echo "   • Preenchendo nome"
send_ui_command "tap 400 300"  # Campo nome
sleep 1
send_ui_command "text 'Exercício Matinal'"
sleep 1

echo "   • Selecionando horário"
send_ui_command "tap 400 400"  # Botão horário
sleep 2
send_ui_command "tap 400 600"  # OK do time picker
sleep 1

echo "   • Selecionando dias"
send_ui_command "tap 200 500"  # Segunda
send_ui_command "tap 300 500"  # Terça
send_ui_command "tap 400 500"  # Quarta
sleep 1

echo "   • Salvando rotina"
send_ui_command "key 4"  # Voltar ou usar menu save
sleep 2
screenshot "05_routine_added"

# 4. Monitorar logs
echo ""
echo "4️⃣  Monitorando logs (10 segundos)..."
timeout 10s adb logcat -s "Rotine:*" "Room:*" "SQLiteDatabase:*" &
LOGCAT_PID=$!
sleep 10

# 5. Testar funcionalidades principais
echo ""
echo "5️⃣  Testando funcionalidades..."

# Testar checkbox
echo "   • Marcando rotina como concluída"
send_ui_command "tap 100 400"  # Checkbox aproximado
sleep 2
screenshot "06_routine_completed"

# Testar filtros
echo "   • Testando filtro por dia"
send_ui_command "tap 300 200"  # Chip de filtro
sleep 2
screenshot "07_day_filter"

# 6. Informações do banco de dados
echo ""
echo "6️⃣  Verificando banco de dados..."
echo "📊 Informações do banco (requer root ou debug):"
adb shell "run-as $PACKAGE ls -la databases/" 2>/dev/null || echo "   ℹ️  Acesso ao banco requer root/debug"

# 7. Verificar permissões
echo ""
echo "7️⃣  Verificando permissões..."
adb shell dumpsys package "$PACKAGE" | grep -A 10 "requested permissions:"

# 8. Estatísticas de uso
echo ""
echo "8️⃣  Coletando estatísticas..."
adb shell dumpsys package "$PACKAGE" | grep -E "(versionCode|versionName|firstInstallTime|lastUpdateTime)"

echo ""
echo "📊 RELATÓRIO DE TESTES"
echo "===================="

# Verificar se o processo está rodando
PID=$(adb shell pidof "$PACKAGE")
if [ -n "$PID" ]; then
    echo "✅ Aplicativo em execução (PID: $PID)"
    
    # Uso de memória
    echo "📈 Uso de memória:"
    adb shell dumpsys meminfo "$PACKAGE" | grep -A 5 "App Summary"
    
else
    echo "❌ Aplicativo não está em execução"
fi

# Verificar crash logs
echo ""
echo "💥 Verificando crashes..."
CRASHES=$(adb shell dumpsys dropbox --print system_app_crash | grep -c "$PACKAGE" || echo "0")
echo "   Crashes encontrados: $CRASHES"

# Verificar ANRs
ANRS=$(adb shell dumpsys dropbox --print system_app_anr | grep -c "$PACKAGE" || echo "0")
echo "   ANRs encontrados: $ANRS"

echo ""
echo "🎯 COMANDOS MANUAIS ÚTEIS"
echo "========================"
echo ""
echo "🔍 Logs específicos:"
echo "   adb logcat | grep -E '(Rotine|Room|Notification)'"
echo ""
echo "📊 Monitorar banco:"
echo "   adb logcat | grep SQLite"
echo ""
echo "🔔 Testar notificações:"
echo "   adb shell cmd notification post -S bigtext -t 'Teste Rotine' 'Tag' 'Mensagem de teste'"
echo ""
echo "🗂️  Explorar dados:"
echo "   adb shell run-as $PACKAGE"
echo ""
echo "🔄 Limpar dados:"
echo "   adb shell pm clear $PACKAGE"
echo ""
echo "📱 Forçar parada:"
echo "   adb shell am force-stop $PACKAGE"
echo ""
echo "🚀 Reiniciar:"
echo "   adb shell am start -n $MAIN_ACTIVITY"
echo ""

echo "✅ TESTES CONCLUÍDOS!"
echo ""
echo "📸 Screenshots salvos em: test_screenshots/"
echo "💡 Execute testes manuais complementares na interface"
echo "🐛 Reporte bugs encontrados com logs detalhados"
