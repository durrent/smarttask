package id.darrent.smarttask.repository;

import android.content.Context;

import java.util.List;

import id.darrent.smarttask.dao.TaskDao;
import id.darrent.smarttask.database.TaskDatabase;
import id.darrent.smarttask.model.Task;

public class TaskRepository {

    private TaskDao taskDao;

    public TaskRepository(Context context) {
        TaskDatabase db = TaskDatabase.getInstance(context);
        taskDao = db.taskDao();
    }

    public void insert(Task task) {
        taskDao.insert(task);
    }

    public void update(Task task) {
        taskDao.update(task);
    }

    public void delete(Task task) {
        taskDao.delete(task);
    }

    public List<Task> getAllTasks() {
        return taskDao.getAllTasks();
    }
}