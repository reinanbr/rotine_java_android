package com.example.rotine.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import com.example.rotine.database.Converters;
import java.util.Date;

/**
 * Entidade que registra o histórico de conclusão das rotinas
 * Usado para gerar estatísticas e acompanhar progresso
 */
@Entity(tableName = "routine_completion")
@TypeConverters(Converters.class)
public class RoutineCompletion {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private long routineId;
    private Date completedAt;
    private int weekOfYear;
    private int year;
    private int dayOfWeek; // 1=Segunda, 7=Domingo
    
    // Construtores
    public RoutineCompletion() {
    }
    
    public RoutineCompletion(long routineId, Date completedAt, int weekOfYear, int year, int dayOfWeek) {
        this.routineId = routineId;
        this.completedAt = completedAt;
        this.weekOfYear = weekOfYear;
        this.year = year;
        this.dayOfWeek = dayOfWeek;
    }
    
    // Getters e Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public long getRoutineId() {
        return routineId;
    }
    
    public void setRoutineId(long routineId) {
        this.routineId = routineId;
    }
    
    public Date getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(Date completedAt) {
        this.completedAt = completedAt;
    }
    
    public int getWeekOfYear() {
        return weekOfYear;
    }
    
    public void setWeekOfYear(int weekOfYear) {
        this.weekOfYear = weekOfYear;
    }
    
    public int getYear() {
        return year;
    }
    
    public void setYear(int year) {
        this.year = year;
    }
    
    public int getDayOfWeek() {
        return dayOfWeek;
    }
    
    public void setDayOfWeek(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }
}
