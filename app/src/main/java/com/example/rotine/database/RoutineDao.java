package com.example.rotine.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.rotine.model.Routine;
import java.util.List;

/**
 * DAO (Data Access Object) para operações com a entidade Routine
 * Define todos os métodos de acesso aos dados das rotinas
 */
@Dao
public interface RoutineDao {
    
    /**
     * Insere uma nova rotina no banco
     */
    @Insert
    long insertRoutine(Routine routine);
    
    /**
     * Atualiza uma rotina existente
     */
    @Update
    void updateRoutine(Routine routine);
    
    /**
     * Deleta uma rotina
     */
    @Delete
    void deleteRoutine(Routine routine);
    
    /**
     * Busca todas as rotinas ativas
     */
    @Query("SELECT * FROM routines WHERE isActive = 1 ORDER BY time ASC")
    LiveData<List<Routine>> getAllActiveRoutines();
    
    /**
     * Busca todas as rotinas ativas (síncrono)
     */
    @Query("SELECT * FROM routines WHERE isActive = 1 ORDER BY time ASC")
    List<Routine> getAllActiveRoutinesSync();
    
    /**
     * Busca rotinas por dia da semana
     */
    @Query("SELECT * FROM routines WHERE isActive = 1 AND daysOfWeek LIKE '%' || :dayOfWeek || '%' ORDER BY time ASC")
    LiveData<List<Routine>> getRoutinesByDay(int dayOfWeek);
    
    /**
     * Busca rotinas por dia da semana (síncrono)
     */
    @Query("SELECT * FROM routines WHERE isActive = 1 AND daysOfWeek LIKE '%' || :dayOfWeek || '%' ORDER BY time ASC")
    List<Routine> getRoutinesByDaySync(int dayOfWeek);
    
    /**
     * Busca uma rotina por ID
     */
    @Query("SELECT * FROM routines WHERE id = :id")
    LiveData<Routine> getRoutineById(long id);
    
    /**
     * Busca uma rotina por ID (síncrono)
     */
    @Query("SELECT * FROM routines WHERE id = :id")
    Routine getRoutineByIdSync(long id);
    
    /**
     * Marca/desmarca uma rotina como concluída
     */
    @Query("UPDATE routines SET isCompleted = :isCompleted, lastCompletedAt = :lastCompletedAt WHERE id = :id")
    void updateRoutineCompletion(long id, boolean isCompleted, long lastCompletedAt);
    
    /**
     * Reseta o status de conclusão de todas as rotinas
     * Usado no início de cada dia
     */
    @Query("UPDATE routines SET isCompleted = 0")
    void resetAllCompletionStatus();
    
    /**
     * Busca rotinas por nome (busca)
     */
    @Query("SELECT * FROM routines WHERE isActive = 1 AND name LIKE '%' || :searchQuery || '%' ORDER BY time ASC")
    LiveData<List<Routine>> searchRoutines(String searchQuery);
    
    /**
     * Conta o total de rotinas ativas
     */
    @Query("SELECT COUNT(*) FROM routines WHERE isActive = 1")
    int getActiveRoutinesCount();
    
    /**
     * Conta rotinas concluídas
     */
    @Query("SELECT COUNT(*) FROM routines WHERE isActive = 1 AND isCompleted = 1")
    int getCompletedRoutinesCount();
}
