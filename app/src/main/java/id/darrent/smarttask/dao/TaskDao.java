package id.darrent.smarttask.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import id.darrent.smarttask.model.Task;

@Dao
public interface TaskDao {

    @Insert
    void insert(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    // 🔥 HARUS SAMA DENGAN tableName = "task"
    @Query("SELECT * FROM task")
    List<Task> getAllTasks();
}