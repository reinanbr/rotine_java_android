package com.example.rotine.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import com.example.rotine.database.Converters;
import java.util.Date;
import java.util.List;

/**
 * Entidade que representa uma rotina/atividade
 * Cada rotina possui nome, dias da semana, horário e status de conclusão
 */
@Entity(tableName = "routines")
@TypeConverters(Converters.class)
public class Routine {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private String name;
    private List<Integer> daysOfWeek; // 1=Segunda, 2=Terça, ..., 7=Domingo
    private String time; // Formato HH:MM
    private boolean isCompleted;
    private Date createdAt;
    private Date lastCompletedAt;
    private boolean isActive;
    
    // Construtores
    public Routine() {
        this.createdAt = new Date();
        this.isActive = true;
        this.isCompleted = false;
    }
    
    public Routine(String name, List<Integer> daysOfWeek, String time) {
        this();
        this.name = name;
        this.daysOfWeek = daysOfWeek;
        this.time = time;
    }
    
    // Getters e Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public List<Integer> getDaysOfWeek() {
        return daysOfWeek;
    }
    
    public void setDaysOfWeek(List<Integer> daysOfWeek) {
        this.daysOfWeek = daysOfWeek;
    }
    
    public String getTime() {
        return time;
    }
    
    public void setTime(String time) {
        this.time = time;
    }
    
    public boolean isCompleted() {
        return isCompleted;
    }
    
    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public Date getLastCompletedAt() {
        return lastCompletedAt;
    }
    
    public void setLastCompletedAt(Date lastCompletedAt) {
        this.lastCompletedAt = lastCompletedAt;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    /**
     * Verifica se a rotina deve ocorrer no dia especificado
     * @param dayOfWeek Dia da semana (1=Segunda, 7=Domingo)
     * @return true se a rotina ocorre neste dia
     */
    public boolean occursOnDay(int dayOfWeek) {
        return daysOfWeek != null && daysOfWeek.contains(dayOfWeek);
    }
    
    /**
     * Retorna uma representação textual dos dias da semana
     */
    public String getDaysOfWeekString() {
        if (daysOfWeek == null || daysOfWeek.isEmpty()) {
            return "Nenhum dia";
        }
        
        String[] dayNames = {"", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom"};
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < daysOfWeek.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(dayNames[daysOfWeek.get(i)]);
        }
        
        return sb.toString();
    }
}
