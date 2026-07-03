package id.darrent.smarttask.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "task")
public class Task implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private String description;
    private String date;
    private String time;
    private String priority;
    private String location;
    private boolean completed;

    public Task(String title, String description, String date, String time,
                String priority, String location, boolean completed) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.priority = priority;
        this.location = location;
        this.completed = completed;
    }

    // GETTER SETTER
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }
    public String getTime() { return time; }

    public String getPriority() { return priority; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}