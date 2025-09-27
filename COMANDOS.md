# 📱 Rotine - Comandos para APK, Instalação e Teste

## 🚀 **Comandos Principais**

### **1. Build Completo + Instalação + Teste**
```bash
# Executa tudo automaticamente
./build-install-test.sh
```

### **2. Comandos Individuais**

#### **Gerar APK Debug**
```bash
# Limpar e compilar
./gradlew clean
./gradlew assembleDebug

# APK será criado em:
# app/build/outputs/apk/debug/app-debug.apk
```

#### **Gerar APK Release (Produção)**
```bash
# Script completo com assinatura
./build-release.sh

# Ou manualmente:
./gradlew assembleRelease
```

#### **Instalar no Dispositivo**
```bash
# Verificar dispositivos conectados
adb devices

# Instalar APK Debug
adb install app/build/outputs/apk/debug/app-debug.apk

# Instalar APK Release
adb install app/build/outputs/apk/release/app-release.apk

# Reinstalar (sobrescrever)
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

#### **Iniciar Aplicativo**
```bash
# Iniciar app
adb shell am start -n com.example.rotine/.ui.activities.MainActivity

# Forçar parada
adb shell am force-stop com.example.rotine
```

## 🧪 **Comandos de Teste**

### **Testes Automatizados**
```bash
# Executar bateria de testes
./test-app.sh
```

### **Logs e Debug**
```bash
# Logs gerais do app
adb logcat | grep Rotine

# Logs detalhados (Room, notificações)
adb logcat | grep -E "(Rotine|Room|AlarmManager|NotificationManager)"

# Logs do SQLite
adb logcat | grep SQLite

# Logs de crashes
adb logcat | grep AndroidRuntime
```

### **Informações do App**
```bash
# Verificar se está instalado
adb shell pm list packages | grep rotine

# Informações detalhadas
adb shell pm dump com.example.rotine

# Uso de memória
adb shell dumpsys meminfo com.example.rotine

# Permissões concedidas
adb shell dumpsys package com.example.rotine | grep permissions
```

## 🔧 **Comandos de Desenvolvimento**

### **Limpeza e Build**
```bash
# Limpar projeto
./gradlew clean

# Compilar apenas (sem instalar)
./gradlew assembleDebug

# Compilar release
./gradlew assembleRelease

# Executar testes unitários
./gradlew test

# Gerar relatório de dependências
./gradlew dependencies
```

### **Gerenciamento do App**
```bash
# Desinstalar
adb uninstall com.example.rotine

# Limpar dados (manter app instalado)
adb shell pm clear com.example.rotine

# Backup dos dados
adb backup -f rotine_backup.ab com.example.rotine

# Restore dos dados
adb restore rotine_backup.ab
```

### **Debug de Banco de Dados**
```bash
# Acessar dados do app (requer root/debug)
adb shell
run-as com.example.rotine
ls -la databases/
cat databases/rotine_database

# Ou via SQLite (se disponível)
adb shell run-as com.example.rotine
sqlite3 databases/rotine_database
.tables
.schema routines
SELECT * FROM routines;
```

## 🔔 **Teste de Notificações**

### **Notificação Manual (Teste)**
```bash
# Enviar notificação de teste
adb shell cmd notification post -S bigtext -t "Rotine Teste" "test_tag" "Esta é uma notificação de teste"

# Limpar todas as notificações
adb shell cmd notification clear
```

### **Verificar Alarms**
```bash
# Listar alarmes agendados
adb shell dumpsys alarm | grep rotine
```

## 📊 **Monitoramento**

### **Performance**
```bash
# CPU e memória em tempo real
adb shell top | grep rotine

# Monitorar network
adb shell dumpsys netstats detail | grep rotine

# Battery usage
adb shell dumpsys batterystats | grep rotine
```

### **Screenshots para Testes**
```bash
# Capturar screenshot
adb shell screencap -p /sdcard/screenshot.png
adb pull /sdcard/screenshot.png

# Gravar tela (Android 10+)
adb shell screenrecord /sdcard/recording.mp4
# (parar com Ctrl+C)
adb pull /sdcard/recording.mp4
```

## 🔄 **Workflow Completo**

### **Desenvolvimento → Teste → Deploy**
```bash
# 1. Desenvolvimento
./gradlew clean assembleDebug

# 2. Instalar e testar
adb install -r app/build/outputs/apk/debug/app-debug.apk
./test-app.sh

# 3. Verificar logs
adb logcat | grep -E "(Rotine|AndroidRuntime)"

# 4. Build final
./build-release.sh

# 5. Teste final do release
adb install app/build/outputs/apk/release/app-release.apk
```

## ⚡ **Comandos Rápidos**

```bash
# Build + Install + Run (tudo em um)
./gradlew clean assembleDebug && adb install -r app/build/outputs/apk/debug/app-debug.apk && adb shell am start -n com.example.rotine/.ui.activities.MainActivity

# Reinstalar rapidamente
adb uninstall com.example.rotine && adb install app/build/outputs/apk/debug/app-debug.apk

# Debug rápido
adb logcat -c && adb logcat | grep -E "(Rotine|AndroidRuntime)"
```

## 🐛 **Troubleshooting**

### **Problemas Comuns**
```bash
# Gradle wrapper não executável
chmod +x gradlew

# Dispositivo não autorizado
adb kill-server && adb start-server

# Port ocupado
adb kill-server && adb start-server

# Limpar cache do gradle
./gradlew clean && rm -rf ~/.gradle/caches/

# Reset completo do ADB
sudo adb kill-server && sudo adb start-server
```

### **Verificações de Saúde**
```bash
# Verificar Java version
java -version

# Verificar Android SDK
adb version

# Verificar Gradle
./gradlew --version

# Verificar dispositivo
adb shell getprop ro.build.version.release
```

---

## 📋 **Execução Recomendada**

1. **Primeira execução**: `./build-install-test.sh`
2. **Desenvolvimento**: `./gradlew clean assembleDebug && adb install -r app/build/outputs/apk/debug/app-debug.apk`
3. **Testes detalhados**: `./test-app.sh`
4. **Build final**: `./build-release.sh`
