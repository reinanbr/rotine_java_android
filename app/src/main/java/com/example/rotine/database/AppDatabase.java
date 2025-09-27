package com.example.rotine.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import com.example.rotine.model.Routine;
import com.example.rotine.model.RoutineCompletion;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Classe principal do banco de dados Room
 * Configura o banco SQLite e fornece acesso aos DAOs
 */
@Database(
    entities = {Routine.class, RoutineCompletion.class},
    version = 1,
    exportSchema = false
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    
    // Nome do banco de dados
    private static final String DATABASE_NAME = "rotine_database";
    
    // Instância singleton do banco
    private static volatile AppDatabase INSTANCE;
    
    // Executor para operações em background
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);
    
    // Métodos abstratos para acessar os DAOs
    public abstract RoutineDao routineDao();
    public abstract RoutineCompletionDao routineCompletionDao();
    
    /**
     * Obtém a instância singleton do banco de dados
     */
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DATABASE_NAME
                    )
                    .fallbackToDestructiveMigration() // Recrear banco se necessário
                    .build();
                }
            }
        }
        return INSTANCE;
    }
    
    /**
     * Limpa a instância do banco (usado em testes)
     */
    public static void clearInstance() {
        if (INSTANCE != null) {
            INSTANCE.close();
            INSTANCE = null;
        }
    }
}
