package com.example.taskmanager.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.taskmanager.db.model.Task;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert
    void Insert(Task task);

    @Query("SELECT * FROM tasks_table")
    List<Task> getAllTasks();

    @Delete
    void delete(Task task);
    @Query("SELECT * FROM tasks_table WHERE startDate = :selectedDate")
    List<Task> getTasksByDate(String selectedDate);
}
