package com.example.memorygame;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {HighScore.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract HighScoreDao highScoreDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "game_database")
                            .allowMainThreadQueries() // برای سادگی در ترد اصلی، اما در پروژه واقعی بهتر است حذف شود
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}