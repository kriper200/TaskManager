package com.example.taskmanager.db.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks_table")
public class Task {
    @PrimaryKey(autoGenerate = true)
    int id;
    String name, startDate, endDate, startTime, endTime, Note;

    public Task(String name, String startDate, String endDate, String startTime, String endTime, String Note){
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.Note = Note;
    }

    public void setId(int id) { this.id = id; }
    public int getId() { return id; }

    public void setName(String name) {this.name = name;}
    public String getName() {return name;}

    public void setStartDate(String date) {this.startDate = date;}
    public String getStartDate() {return startDate;}

    public void setEndDate(String date){this.endDate = date;}
    public String getEndDate(){return this.endDate;}

    public void setStartTime(String time){this.startTime = time;}
    public String getStartTime(){return this.startTime;}

    public void setEndTime(String time){this.endTime = time;}
    public String getEndTime(){return this.endTime;}

    public void setNote(String note){this.Note = note;}
    public String getNote(){return this.Note;}
}
