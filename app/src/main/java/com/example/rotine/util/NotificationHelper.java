package com.example.rotine.util;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.example.rotine.R;
import com.example.rotine.model.Routine;
import com.example.rotine.ui.activities.MainActivity;
import java.util.Calendar;
import java.util.List;

/**
 * Gerenciador de notificações do aplicativo
 * Responsável por criar, agendar e exibir notificações das rotinas
 */
public class NotificationHelper {
    
    private static final String CHANNEL_ID = "routine_notifications";
    private static final String CHANNEL_NAME = "Notificações de Rotina";
    private static final String CHANNEL_DESCRIPTION = "Notificações para lembrar das suas rotinas";
    
    private Context context;
    private NotificationManager notificationManager;
    
    public NotificationHelper(Context context) {
        this.context = context;
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannel();
    }
    
    /**
     * Cria o canal de notificação (necessário para Android 8.0+)
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESCRIPTION);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 250, 250, 250});
            
            notificationManager.createNotificationChannel(channel);
        }
    }
    
    /**
     * Exibe uma notificação para uma rotina
     */
    public void showRoutineNotification(Routine routine) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Hora da sua rotina!")
            .setContentText(routine.getName())
            .setStyle(new NotificationCompat.BigTextStyle()
                .bigText("É hora de realizar: " + routine.getName() + 
                        "\nHorário: " + routine.getTime()))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(new long[]{0, 250, 250, 250});
        
        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(context);
        notificationManagerCompat.notify((int) routine.getId(), builder.build());
    }
    
    /**
     * Agenda notificações para uma rotina
     */
    public void scheduleRoutineNotifications(Routine routine) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        
        if (routine.getDaysOfWeek() == null || routine.getDaysOfWeek().isEmpty()) {
            return;
        }
        
        // Parse do horário
        String[] timeParts = routine.getTime().split(":");
        int hour = Integer.parseInt(timeParts[0]);
        int minute = Integer.parseInt(timeParts[1]);
        
        // Agenda para cada dia da semana
        for (Integer dayOfWeek : routine.getDaysOfWeek()) {
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            
            // Converte nosso formato (1=Segunda) para Calendar (2=Segunda)
            int calendarDayOfWeek = dayOfWeek == 7 ? Calendar.SUNDAY : dayOfWeek + 1;
            calendar.set(Calendar.DAY_OF_WEEK, calendarDayOfWeek);
            
            // Se o horário já passou hoje, agenda para a próxima semana
            if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
                calendar.add(Calendar.WEEK_OF_YEAR, 1);
            }
            
            Intent intent = new Intent(context, NotificationReceiver.class);
            intent.putExtra("routine_id", routine.getId());
            intent.putExtra("routine_name", routine.getName());
            
            int requestCode = (int) (routine.getId() * 10 + dayOfWeek);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            
            // Agenda alarme repetitivo semanal
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
                );
            } else {
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY * 7,
                    pendingIntent
                );
            }
        }
    }
    
    /**
     * Cancela notificações de uma rotina
     */
    public void cancelRoutineNotifications(Routine routine) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        
        if (routine.getDaysOfWeek() == null) {
            return;
        }
        
        for (Integer dayOfWeek : routine.getDaysOfWeek()) {
            Intent intent = new Intent(context, NotificationReceiver.class);
            int requestCode = (int) (routine.getId() * 10 + dayOfWeek);
            
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            
            alarmManager.cancel(pendingIntent);
        }
    }
    
    /**
     * Reagenda todas as notificações (usado após reboot)
     */
    public void rescheduleAllNotifications(List<Routine> routines) {
        for (Routine routine : routines) {
            if (routine.isActive()) {
                scheduleRoutineNotifications(routine);
            }
        }
    }
    
    /**
     * Cancela uma notificação específica
     */
    public void cancelNotification(int notificationId) {
        notificationManager.cancel(notificationId);
    }
}
