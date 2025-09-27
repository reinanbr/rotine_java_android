package com.example.rotine.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.rotine.database.AppDatabase;
import com.example.rotine.database.RoutineDao;
import com.example.rotine.database.RoutineCompletionDao;
import com.example.rotine.model.Routine;
import com.example.rotine.model.RoutineCompletion;
import com.example.rotine.model.WeeklyStats;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Future;

/**
 * Repositório para gerenciar dados das rotinas
 * Abstrai o acesso ao banco de dados e fornece uma API limpa para a UI
 */
public class RoutineRepository {
    
    private RoutineDao routineDao;
    private RoutineCompletionDao completionDao;
    private LiveData<List<Routine>> allRoutines;
    
    public RoutineRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        routineDao = database.routineDao();
        completionDao = database.routineCompletionDao();
        allRoutines = routineDao.getAllActiveRoutines();
    }
    
    // === Operações com Rotinas ===
    
    /**
     * Busca todas as rotinas ativas
     */
    public LiveData<List<Routine>> getAllRoutines() {
        return allRoutines;
    }
    
    /**
     * Busca rotinas por dia da semana
     */
    public LiveData<List<Routine>> getRoutinesByDay(int dayOfWeek) {
        return routineDao.getRoutinesByDay(dayOfWeek);
    }
    
    /**
     * Busca uma rotina por ID
     */
    public LiveData<Routine> getRoutineById(long id) {
        return routineDao.getRoutineById(id);
    }
    
    /**
     * Insere uma nova rotina
     */
    public Future<Long> insertRoutine(Routine routine) {
        return AppDatabase.databaseWriteExecutor.submit(() -> 
            routineDao.insertRoutine(routine));
    }
    
    /**
     * Atualiza uma rotina
     */
    public void updateRoutine(Routine routine) {
        AppDatabase.databaseWriteExecutor.execute(() -> 
            routineDao.updateRoutine(routine));
    }
    
    /**
     * Deleta uma rotina
     */
    public void deleteRoutine(Routine routine) {
        AppDatabase.databaseWriteExecutor.execute(() -> 
            routineDao.deleteRoutine(routine));
    }
    
    /**
     * Marca/desmarca uma rotina como concluída
     */
    public void toggleRoutineCompletion(long routineId, boolean isCompleted) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long timestamp = isCompleted ? System.currentTimeMillis() : 0;
            routineDao.updateRoutineCompletion(routineId, isCompleted, timestamp);
            
            // Se foi marcada como concluída, registra no histórico
            if (isCompleted) {
                Calendar cal = Calendar.getInstance();
                RoutineCompletion completion = new RoutineCompletion(
                    routineId,
                    new Date(),
                    cal.get(Calendar.WEEK_OF_YEAR),
                    cal.get(Calendar.YEAR),
                    getDayOfWeekNumber(cal.get(Calendar.DAY_OF_WEEK))
                );
                completionDao.insertCompletion(completion);
            }
        });
    }
    
    /**
     * Busca rotinas (busca por nome)
     */
    public LiveData<List<Routine>> searchRoutines(String query) {
        return routineDao.searchRoutines(query);
    }
    
    // === Operações com Histórico ===
    
    /**
     * Busca completions por semana
     */
    public LiveData<List<RoutineCompletion>> getCompletionsByWeek(int weekOfYear, int year) {
        return completionDao.getCompletionsByWeek(weekOfYear, year);
    }
    
    /**
     * Gera estatísticas das últimas semanas
     */
    public Future<List<WeeklyStats>> getWeeklyStats(int numberOfWeeks) {
        return AppDatabase.databaseWriteExecutor.submit(() -> {
            List<WeeklyStats> stats = new ArrayList<>();
            Calendar cal = Calendar.getInstance();
            
            for (int i = 0; i < numberOfWeeks; i++) {
                int week = cal.get(Calendar.WEEK_OF_YEAR);
                int year = cal.get(Calendar.YEAR);
                
                // Conta completions da semana
                int completions = completionDao.getCompletionsCountByWeek(week, year);
                
                // Estima total de rotinas possíveis (simplificado)
                int totalRoutines = routineDao.getActiveRoutinesCount() * 7; // Por semana
                
                WeeklyStats weekStats = new WeeklyStats(week, year, totalRoutines, completions);
                weekStats.setWeekRange(getWeekRangeString(cal));
                stats.add(weekStats);
                
                // Retrocede uma semana
                cal.add(Calendar.WEEK_OF_YEAR, -1);
            }
            
            return stats;
        });
    }
    
    /**
     * Obter estatísticas da semana atual
     */
    public Future<WeeklyStats> getCurrentWeekStats() {
        return AppDatabase.databaseWriteExecutor.submit(() -> {
            Calendar cal = Calendar.getInstance();
            int week = cal.get(Calendar.WEEK_OF_YEAR);
            int year = cal.get(Calendar.YEAR);
            
            int completions = completionDao.getCompletionsCountByWeek(week, year);
            int totalRoutines = routineDao.getActiveRoutinesCount();
            int completedToday = routineDao.getCompletedRoutinesCount();
            
            WeeklyStats stats = new WeeklyStats(week, year, totalRoutines, completedToday);
            stats.setWeekRange(getWeekRangeString(cal));
            
            return stats;
        });
    }
    
    // === Métodos Auxiliares ===
    
    /**
     * Converte dia da semana do Calendar para nosso formato
     * Calendar: 1=Domingo, 2=Segunda, etc.
     * Nosso: 1=Segunda, 2=Terça, etc.
     */
    private int getDayOfWeekNumber(int calendarDayOfWeek) {
        return calendarDayOfWeek == Calendar.SUNDAY ? 7 : calendarDayOfWeek - 1;
    }
    
    /**
     * Gera string representando o range da semana
     */
    private String getWeekRangeString(Calendar cal) {
        Calendar startOfWeek = (Calendar) cal.clone();
        startOfWeek.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        
        Calendar endOfWeek = (Calendar) startOfWeek.clone();
        endOfWeek.add(Calendar.DAY_OF_WEEK, 6);
        
        return String.format("%02d/%02d - %02d/%02d",
            startOfWeek.get(Calendar.DAY_OF_MONTH),
            startOfWeek.get(Calendar.MONTH) + 1,
            endOfWeek.get(Calendar.DAY_OF_MONTH),
            endOfWeek.get(Calendar.MONTH) + 1);
    }
    
    /**
     * Reseta status de conclusão (usado diariamente)
     */
    public void resetDailyCompletions() {
        AppDatabase.databaseWriteExecutor.execute(() -> 
            routineDao.resetAllCompletionStatus());
    }
}
