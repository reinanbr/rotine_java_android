package com.example.rotine.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.rotine.model.Routine;
import com.example.rotine.model.WeeklyStats;
import com.example.rotine.repository.RoutineRepository;
import com.example.rotine.util.NotificationHelper;
import java.util.List;
import java.util.concurrent.Future;

/**
 * ViewModel para gerenciar dados das rotinas
 * Fornece uma camada entre a UI e o repositório de dados
 */
public class RoutineViewModel extends AndroidViewModel {
    
    private RoutineRepository repository;
    private NotificationHelper notificationHelper;
    private LiveData<List<Routine>> allRoutines;
    
    public RoutineViewModel(@NonNull Application application) {
        super(application);
        repository = new RoutineRepository(application);
        notificationHelper = new NotificationHelper(application);
        allRoutines = repository.getAllRoutines();
    }
    
    // === Operações com Rotinas ===
    
    /**
     * Obtém todas as rotinas ativas
     */
    public LiveData<List<Routine>> getAllRoutines() {
        return allRoutines;
    }
    
    /**
     * Obtém rotinas por dia da semana
     */
    public LiveData<List<Routine>> getRoutinesByDay(int dayOfWeek) {
        return repository.getRoutinesByDay(dayOfWeek);
    }
    
    /**
     * Obtém uma rotina por ID
     */
    public LiveData<Routine> getRoutineById(long id) {
        return repository.getRoutineById(id);
    }
    
    /**
     * Insere uma nova rotina
     */
    public void insertRoutine(Routine routine) {
        Future<Long> future = repository.insertRoutine(routine);
        
        // Agendar notificações após inserção
        new Thread(() -> {
            try {
                Long routineId = future.get();
                routine.setId(routineId);
                notificationHelper.scheduleRoutineNotifications(routine);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    /**
     * Atualiza uma rotina existente
     */
    public void updateRoutine(Routine routine) {
        // Cancelar notificações antigas
        notificationHelper.cancelRoutineNotifications(routine);
        
        // Atualizar no banco
        repository.updateRoutine(routine);
        
        // Reagendar notificações
        if (routine.isActive()) {
            notificationHelper.scheduleRoutineNotifications(routine);
        }
    }
    
    /**
     * Deleta uma rotina
     */
    public void deleteRoutine(Routine routine) {
        // Cancelar notificações
        notificationHelper.cancelRoutineNotifications(routine);
        
        // Deletar do banco
        repository.deleteRoutine(routine);
    }
    
    /**
     * Marca/desmarca uma rotina como concluída
     */
    public void toggleRoutineCompletion(long routineId, boolean isCompleted) {
        repository.toggleRoutineCompletion(routineId, isCompleted);
    }
    
    /**
     * Busca rotinas por nome
     */
    public LiveData<List<Routine>> searchRoutines(String query) {
        return repository.searchRoutines(query);
    }
    
    // === Operações com Estatísticas ===
    
    /**
     * Obtém estatísticas das últimas semanas
     */
    public Future<List<WeeklyStats>> getWeeklyStats(int numberOfWeeks) {
        return repository.getWeeklyStats(numberOfWeeks);
    }
    
    /**
     * Obtém estatísticas da semana atual
     */
    public Future<WeeklyStats> getCurrentWeekStats() {
        return repository.getCurrentWeekStats();
    }
    
    // === Operações de Manutenção ===
    
    /**
     * Reseta status de conclusão (chamado diariamente)
     */
    public void resetDailyCompletions() {
        repository.resetDailyCompletions();
    }
    
    /**
     * Reagenda todas as notificações
     */
    public void rescheduleAllNotifications() {
        new Thread(() -> {
            try {
                List<Routine> routines = allRoutines.getValue();
                if (routines != null) {
                    notificationHelper.rescheduleAllNotifications(routines);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
