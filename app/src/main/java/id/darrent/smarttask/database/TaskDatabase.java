package id.darrent.smarttask.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import id.darrent.smarttask.dao.TaskDao;
import id.darrent.smarttask.model.Task;

@Database(entities = {Task.class}, version = 2, exportSchema = false)
public abstract class TaskDatabase extends RoomDatabase {

    private static TaskDatabase instance;

    public abstract TaskDao taskDao();

    public static synchronized TaskDatabase getInstance(Context context) {

        if (instance == null) {

            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            TaskDatabase.class,
                            "smarttask_db"
                    )
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries() // 🔥 INI YANG FIX CRASH
                    .build();
        }

        return instance;
    }
}