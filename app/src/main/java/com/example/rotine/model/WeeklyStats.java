package com.example.rotine.model;

/**
 * Classe para representar estatísticas semanais
 * Usada para exibir o progresso do usuário
 */
public class WeeklyStats {
    
    private int weekOfYear;
    private int year;
    private int totalRoutines;
    private int completedRoutines;
    private float completionPercentage;
    private String weekRange; // Ex: "01/01 - 07/01"
    
    // Construtores
    public WeeklyStats() {
    }
    
    public WeeklyStats(int weekOfYear, int year, int totalRoutines, int completedRoutines) {
        this.weekOfYear = weekOfYear;
        this.year = year;
        this.totalRoutines = totalRoutines;
        this.completedRoutines = completedRoutines;
        this.completionPercentage = totalRoutines > 0 ? 
            ((float) completedRoutines / totalRoutines) * 100 : 0;
    }
    
    // Getters e Setters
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
    
    public int getTotalRoutines() {
        return totalRoutines;
    }
    
    public void setTotalRoutines(int totalRoutines) {
        this.totalRoutines = totalRoutines;
        updatePercentage();
    }
    
    public int getCompletedRoutines() {
        return completedRoutines;
    }
    
    public void setCompletedRoutines(int completedRoutines) {
        this.completedRoutines = completedRoutines;
        updatePercentage();
    }
    
    public float getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(float completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    public String getWeekRange() {
        return weekRange;
    }
    
    public void setWeekRange(String weekRange) {
        this.weekRange = weekRange;
    }
    
    private void updatePercentage() {
        this.completionPercentage = totalRoutines > 0 ? 
            ((float) completedRoutines / totalRoutines) * 100 : 0;
    }
    
    /**
     * Retorna uma representação textual das estatísticas
     */
    @Override
    public String toString() {
        return String.format("Semana %d/%d: %d/%d (%.1f%%)", 
            weekOfYear, year, completedRoutines, totalRoutines, completionPercentage);
    }
}
