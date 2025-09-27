package com.example.rotine.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.example.rotine.repository.RoutineRepository;
import com.example.rotine.database.AppDatabase;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * BroadcastReceiver para reagendar notificações após o boot do dispositivo
 * Necessário porque os alarmes são perdidos quando o dispositivo é reiniciado
 */
public class BootReceiver extends BroadcastReceiver {
    
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        
        if (Intent.ACTION_BOOT_COMPLETED.equals(action) || 
            Intent.ACTION_MY_PACKAGE_REPLACED.equals(action) ||
            Intent.ACTION_PACKAGE_REPLACED.equals(action)) {
            
            // Reagendar todas as notificações em background
            executor.execute(() -> rescheduleAllNotifications(context));
        }
    }
    
    /**
     * Reagenda todas as notificações das rotinas ativas
     */
    private void rescheduleAllNotifications(Context context) {
        try {
            // Obter todas as rotinas ativas do banco
            AppDatabase database = AppDatabase.getDatabase(context);
            List<com.example.rotine.model.Routine> routines = 
                database.routineDao().getAllActiveRoutinesSync();
            
            // Reagendar notificações
            NotificationHelper notificationHelper = new NotificationHelper(context);
            notificationHelper.rescheduleAllNotifications(routines);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
