package com.example.rotine.database;

import androidx.room.TypeConverter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;

/**
 * Conversores para tipos customizados no Room Database
 * Necessário para armazenar listas e datas no SQLite
 */
public class Converters {
    
    private static final Gson gson = new Gson();
    
    /**
     * Converte Date para timestamp Long
     */
    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }
    
    /**
     * Converte timestamp Long para Date
     */
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }
    
    /**
     * Converte List<Integer> para String JSON
     */
    @TypeConverter
    public static String fromIntegerList(List<Integer> value) {
        return value == null ? null : gson.toJson(value);
    }
    
    /**
     * Converte String JSON para List<Integer>
     */
    @TypeConverter
    public static List<Integer> fromStringToIntegerList(String value) {
        if (value == null) {
            return null;
        }
        Type listType = new TypeToken<List<Integer>>() {}.getType();
        return gson.fromJson(value, listType);
    }
}
