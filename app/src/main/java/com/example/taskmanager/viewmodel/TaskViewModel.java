package com.example.taskmanager.viewmodel;
import com.example.taskmanager.db.AppDataBase;
import com.example.taskmanager.db.model.Task;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import java.util.List;
import java.util.Locale;

public class TaskViewModel extends AndroidViewModel {
    private AppDataBase db;
    public MutableLiveData<List<Task>> filteredTasks = new MutableLiveData<>();
    public MutableLiveData<List<Task>> allTasks = new MutableLiveData<>();
    private String currentSelectedDate;
    public TaskViewModel(Application application) {
        super(application);
        db = AppDataBase.getDataBase(application);
    }


    public void setCurrentSelectedDate(String date) {
        this.currentSelectedDate = date;
    }

    public String getCurrentSelectedDate() {
        return currentSelectedDate;
    }

    public void loadTasksForDate(final String selectedDate) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                List<Task> all = db.taskDao().getAllTasks();
                List<Task> result = new java.util.ArrayList<>();

                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
                try {
                    java.util.Date target = sdf.parse(selectedDate);
                    for (Task t : all) {
                        java.util.Date start = sdf.parse(t.getStartDate());
                        java.util.Date end = sdf.parse(t.getEndDate());
                        if (!target.before(start) && !target.after(end)) {
                            result.add(t);
                        }
                    }
                } catch (Exception e) { e.printStackTrace(); }

                filteredTasks.postValue(result);
            }
        }).start();
    }

    public void loadTasks() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                List<Task> list = db.taskDao().getAllTasks();
                allTasks.postValue(list);
            }
        }).start();
    }

    public void delete(final Task task) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                db.taskDao().delete(task);
                loadTasks();
            }
        }).start();
    }

    public void insert(Task newTask) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                db.taskDao().Insert(newTask);
                loadTasks();
                loadTasksForDate(newTask.getStartDate());
            }
        }).start();
    }
}