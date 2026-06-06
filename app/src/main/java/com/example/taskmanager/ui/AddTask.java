package com.example.taskmanager.ui;

import com.example.taskmanager.viewmodel.TaskViewModel;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TimePicker;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.taskmanager.R;
import com.example.taskmanager.db.AppDataBase;
import com.example.taskmanager.db.model.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;

public class AddTask extends AppCompatActivity {
    private EditText setDateStart;
    private EditText setDateEnd;
    private EditText setTimeStart;
    private EditText setTimeEnd;
    private EditText setNote;

    private TextInputEditText setTaskName;
    private FloatingActionButton btnCancel;

    private FloatingActionButton btnSave;
    private TaskViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView((int) R.layout.activity_add_task);

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        setTaskName = findViewById(R.id.setTaskName);
        setDateStart = findViewById(R.id.setDateStart);
        setTimeStart = findViewById(R.id.setTimeStart);
        setTimeEnd = findViewById(R.id.setTimeEnd);
        setDateEnd = findViewById(R.id.setDateEnd);
        setNote = findViewById(R.id.setNote);
        btnCancel = findViewById(R.id.btnCancel);
        btnSave = findViewById(R.id.btnSave);
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault());
        java.util.Calendar calendar = Calendar.getInstance();
        String currentDate = sdf.format(calendar.getTime());
        setDateStart.setText(currentDate);
        setDateEnd.setText(currentDate);
        setupClickListeners();
    }

    private void setupClickListeners() {
        // Дата начала
        setDateStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog(setDateStart);
            }
        });

        // Дата конца
        setDateEnd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog(setDateEnd);
            }
        });

        // Время начала
        setTimeStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {showTimePickerDialog(setTimeStart);}
        });

        // Время конца
        setTimeEnd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {showTimePickerDialog(setTimeEnd);}
        });

        // Отмена
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Просто закрывает текущее окно
            }
        });
        // Сохранение
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String taskName = setTaskName.getText().toString();

                final String startDate = setDateStart.getText().toString();
                final String endDate = setDateEnd.getText().toString();
                java.util.Calendar calendar = java.util.Calendar.getInstance();
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault());
                String timeStart = setTimeStart.getText().toString();
                if (timeStart.isEmpty()){
                    timeStart = getString(R.string.time_start_default);
                }
                String timeEnd = setTimeEnd.getText().toString();
                if (timeEnd.isEmpty()){
                    timeEnd = getString(R.string.time_end_default);
                }

                final String finalStartTime = timeStart;
                final String finalEndTime = timeEnd;

                final String Note = setNote.getText().toString();


                if (taskName.isEmpty()) {
                    setTaskName.setError(getString(R.string.error_task_name));
                    return;
                }

                try {
                    java.util.Date start = sdf.parse(startDate);
                    java.util.Date end = sdf.parse(endDate);

                    if (start != null && end != null && start.after(end)) {
                        setDateEnd.setError(getString(R.string.error_date_range));
                        return;
                    }

                    if (start.equals(end)){
                        java.text.SimpleDateFormat timeSdf = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault());
                        java.util.Date tStart = timeSdf.parse(timeStart);
                        java.util.Date tEnd = timeSdf.parse(timeEnd);

                        if (tStart != null && tEnd != null && tStart.after(tEnd)){
                            setTimeEnd.setError(getString(R.string.time_error));
                            return;
                        }
                    }
                } catch (java.text.ParseException e) {
                    e.printStackTrace();
                }
                Task newTask = new Task(taskName, startDate, endDate, timeStart, timeEnd, Note);
                viewModel.insert(newTask);
                setResult(RESULT_OK);
                finish();
            }
        });
    }

    // Функция для показа календаря
    private void showDatePickerDialog(final EditText dateField) {
        // Получаем текущую дату, чтобы календарь открывался на сегодняшнем дне
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        // Создаем диалог выбора даты
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        // Записываем выбранную дату в поле
                        String formattedDate = String.format(Locale.getDefault(), "%02d.%02d.%d", dayOfMonth, monthOfYear + 1, year);
                        dateField.setText(formattedDate);
                    }
                }, year, month, day);

        datePickerDialog.show();
    }

    // Функция для показа времени
    private void showTimePickerDialog(final EditText timeField){
        final Calendar c = Calendar.getInstance();
        int Hour = c.get(Calendar.HOUR_OF_DAY);
        int Minute = c.get(Calendar.MINUTE);
        TimePickerDialog.OnTimeSetListener onTimeSetListener = new TimePickerDialog.OnTimeSetListener() {
            @Override
            public void onTimeSet(TimePicker view, int hourOfDay, int minute){
                timeField.setText(String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute));
            }
        };
        int style = AlertDialog.THEME_HOLO_DARK;
        TimePickerDialog timePickerDialog = new TimePickerDialog(this, style, onTimeSetListener,Hour, Minute, true);
        timePickerDialog.setTitle(getString(R.string.dialog_time_title));
        timePickerDialog.show();
    }
}