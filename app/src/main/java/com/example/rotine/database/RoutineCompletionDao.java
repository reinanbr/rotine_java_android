package com.example.rotine.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.rotine.model.RoutineCompletion;
import java.util.List;

/**
 * DAO para operações com histórico de conclusão das rotinas
 * Usado para gerar estatísticas e relatórios
 */
@Dao
public interface RoutineCompletionDao {
    
    /**
     * Insere um registro de conclusão
     */
    @Insert
    long insertCompletion(RoutineCompletion completion);
    
    /**
     * Atualiza um registro de conclusão
     */
    @Update
    void updateCompletion(RoutineCompletion completion);
    
    /**
     * Deleta um registro de conclusão
     */
    @Delete
    void deleteCompletion(RoutineCompletion completion);
    
    /**
     * Busca completions por semana
     */
    @Query("SELECT * FROM routine_completion WHERE weekOfYear = :weekOfYear AND year = :year")
    LiveData<List<RoutineCompletion>> getCompletionsByWeek(int weekOfYear, int year);
    
    /**
     * Busca completions por semana (síncrono)
     */
    @Query("SELECT * FROM routine_completion WHERE weekOfYear = :weekOfYear AND year = :year")
    List<RoutineCompletion> getCompletionsByWeekSync(int weekOfYear, int year);
    
    /**
     * Busca completions de uma rotina específica
     */
    @Query("SELECT * FROM routine_completion WHERE routineId = :routineId ORDER BY completedAt DESC")
    LiveData<List<RoutineCompletion>> getCompletionsByRoutine(long routineId);
    
    /**
     * Conta completions por semana
     */
    @Query("SELECT COUNT(*) FROM routine_completion WHERE weekOfYear = :weekOfYear AND year = :year")
    int getCompletionsCountByWeek(int weekOfYear, int year);
    
    /**
     * Busca completions das últimas N semanas
     */
    @Query("SELECT * FROM routine_completion WHERE year = :year AND weekOfYear >= :startWeek ORDER BY weekOfYear DESC, completedAt DESC")
    List<RoutineCompletion> getRecentCompletions(int year, int startWeek);
    
    /**
     * Busca estatísticas por semana (contagem agrupada)
     */
    @Query("SELECT weekOfYear, year, COUNT(*) as count FROM routine_completion WHERE year = :year AND weekOfYear >= :startWeek GROUP BY weekOfYear, year ORDER BY weekOfYear DESC")
    List<WeeklyCompletionCount> getWeeklyCompletionCounts(int year, int startWeek);
    
    /**
     * Deleta completions antigas (limpeza)
     */
    @Query("DELETE FROM routine_completion WHERE year < :year OR (year = :year AND weekOfYear < :weekOfYear)")
    void deleteOldCompletions(int year, int weekOfYear);
    
    /**
     * Classe auxiliar para estatísticas semanais
     */
    class WeeklyCompletionCount {
        public int weekOfYear;
        public int year;
        public int count;
    }
}
