package com.example.rotine.ui.fragments;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;
import com.example.rotine.R;

/**
 * Fragmento de configurações do aplicativo
 * Permite configurar preferências como notificações, tema, etc.
 */
public class SettingsFragment extends PreferenceFragmentCompat {
    
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";
    private static final String KEY_ABOUT = "about_app";
    private static final String KEY_RESET_DATA = "reset_data";
    private static final String KEY_SHARE_APP = "share_app";
    
    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.preferences, rootKey);
        
        setupPreferences();
    }
    
    /**
     * Configura as preferências e seus listeners
     */
    private void setupPreferences() {
        // Configurar notificações
        setupNotificationPreference();
        
        // Configurar sobre o app
        setupAboutPreference();
        
        // Configurar reset de dados
        setupResetDataPreference();
        
        // Configurar compartilhar app
        setupShareAppPreference();
    }
    
    /**
     * Configura a preferência de notificações
     */
    private void setupNotificationPreference() {
        SwitchPreferenceCompat notificationPref = findPreference(KEY_NOTIFICATIONS);
        if (notificationPref != null) {
            notificationPref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean enabled = (Boolean) newValue;
                
                if (enabled) {
                    // Reagendar todas as notificações
                    // TODO: Implementar reagendamento via ViewModel
                } else {
                    // Cancelar todas as notificações
                    // TODO: Implementar cancelamento via ViewModel
                }
                
                return true;
            });
        }
    }
    
    /**
     * Configura a preferência "Sobre o App"
     */
    private void setupAboutPreference() {
        Preference aboutPref = findPreference(KEY_ABOUT);
        if (aboutPref != null) {
            aboutPref.setOnPreferenceClickListener(preference -> {
                showAboutDialog();
                return true;
            });
        }
    }
    
    /**
     * Configura a preferência de reset de dados
     */
    private void setupResetDataPreference() {
        Preference resetPref = findPreference(KEY_RESET_DATA);
        if (resetPref != null) {
            resetPref.setOnPreferenceClickListener(preference -> {
                showResetDataDialog();
                return true;
            });
        }
    }
    
    /**
     * Configura a preferência de compartilhar app
     */
    private void setupShareAppPreference() {
        Preference sharePref = findPreference(KEY_SHARE_APP);
        if (sharePref != null) {
            sharePref.setOnPreferenceClickListener(preference -> {
                shareApp();
                return true;
            });
        }
    }
    
    /**
     * Exibe dialog com informações sobre o app
     */
    private void showAboutDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = 
            new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        
        builder.setTitle("Sobre o Rotine")
               .setMessage("Rotine v1.0\n\n" +
                          "Aplicativo para gerenciar suas rotinas semanais.\n\n" +
                          "Desenvolvido com:\n" +
                          "• Android SDK 35\n" +
                          "• Java 21\n" +
                          "• Material Design 3\n" +
                          "• SQLite + Room\n\n" +
                          "© 2025 - Todos os direitos reservados")
               .setPositiveButton("OK", null)
               .setNeutralButton("GitHub", (dialog, which) -> {
                   openUrl("https://github.com/yourrepo/rotine");
               })
               .show();
    }
    
    /**
     * Exibe dialog de confirmação para reset de dados
     */
    private void showResetDataDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = 
            new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        
        builder.setTitle("Resetar Dados")
               .setMessage("Esta ação irá deletar TODAS as suas rotinas e dados. " +
                          "Esta ação não pode ser desfeita.\n\n" +
                          "Tem certeza que deseja continuar?")
               .setPositiveButton("Resetar", (dialog, which) -> {
                   resetAllData();
               })
               .setNegativeButton("Cancelar", null)
               .show();
    }
    
    /**
     * Compartilha o aplicativo
     */
    private void shareApp() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Rotine - Gerenciador de Rotinas");
        shareIntent.putExtra(Intent.EXTRA_TEXT, 
            "Confira o Rotine! Um aplicativo incrível para gerenciar suas rotinas semanais.\n\n" +
            "Baixe na Play Store: [Link do app]");
        
        startActivity(Intent.createChooser(shareIntent, "Compartilhar Rotine"));
    }
    
    /**
     * Abre uma URL no navegador
     */
    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }
    
    /**
     * Reseta todos os dados do aplicativo
     */
    private void resetAllData() {
        // TODO: Implementar reset via ViewModel
        // 1. Deletar todas as rotinas
        // 2. Deletar histórico de completions
        // 3. Cancelar todas as notificações
        // 4. Resetar preferências
        
        // Por enquanto, apenas mostrar confirmação
        android.widget.Toast.makeText(getContext(), 
            "Funcionalidade de reset será implementada em breve", 
            android.widget.Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Verifica se as notificações estão habilitadas
     */
    public static boolean areNotificationsEnabled(android.content.Context context) {
        SharedPreferences prefs = androidx.preference.PreferenceManager
            .getDefaultSharedPreferences(context);
        return prefs.getBoolean(KEY_NOTIFICATIONS, true);
    }
}
