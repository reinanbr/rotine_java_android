package com.example.rotine.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.example.rotine.model.Routine;
import com.example.rotine.repository.RoutineRepository;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * BroadcastReceiver para receber e processar notificações de rotinas
 * Executado quando um alarme é disparado
 */
public class NotificationReceiver extends BroadcastReceiver {
    
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    @Override
    public void onReceive(Context context, Intent intent) {
        long routineId = intent.getLongExtra("routine_id", -1);
        String routineName = intent.getStringExtra("routine_name");
        
        if (routineId != -1 && routineName != null) {
            // Criar e exibir notificação
            NotificationHelper notificationHelper = new NotificationHelper(context);
            
            // Criar um objeto Routine temporário para a notificação
            Routine routine = new Routine();
            routine.setId(routineId);
            routine.setName(routineName);
            routine.setTime(getCurrentTime());
            
            notificationHelper.showRoutineNotification(routine);
            
            // Reagendar para a próxima semana (para Android 6.0+)
            executor.execute(() -> {
                try {
                    // Buscar a rotina completa do banco e reagendar
                    RoutineRepository repository = new RoutineRepository(
                        (android.app.Application) context.getApplicationContext()
                    );
                    
                    // Para simplificar, reagendamos todas as notificações
                    // Em uma implementação mais sofisticada, buscaríamos apenas esta rotina
                    rescheduleNotification(context, routine);
                    
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }
    
    /**
     * Reagenda uma notificação específica para a próxima semana
     */
    private void rescheduleNotification(Context context, Routine routine) {
        NotificationHelper notificationHelper = new NotificationHelper(context);
        notificationHelper.scheduleRoutineNotifications(routine);
    }
    
    /**
     * Obtém o horário atual formatado
     */
    private String getCurrentTime() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        return String.format("%02d:%02d", 
            cal.get(java.util.Calendar.HOUR_OF_DAY), 
            cal.get(java.util.Calendar.MINUTE));
    }
}
