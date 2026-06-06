package com.example.taskmanager.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.cardview.widget.CardView;

import com.example.taskmanager.R;


public class TaskCard extends CardView {

    private TextView tvTitle;
    private TextView tvTime;
    private TextView tvNote;
    private ImageButton btnDeleteTask;
    public TaskCard(Context context, String title, String startTime,String endTime, String note) {
        super(context);

        // 1. "Надуваем" разметку внутрь этого объекта
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.card_layout, this, true);

        // 2. Находим элементы
        tvTitle = view.findViewById(R.id.CardTitle);
        tvTime = view.findViewById(R.id.CardTime);
        tvNote = view.findViewById(R.id.CardNote);
        btnDeleteTask = findViewById(R.id.btnDeleteTask);
        String defaultStart = context.getString(R.string.time_start_default);
        String defaultEnd = context.getString(R.string.time_end_default);
        // 3. Устанавливаем данные
        tvTitle.setText(title);
        if (startTime.equals(defaultStart) && endTime.equals(defaultEnd)) {
            tvTime.setText(context.getString(R.string.all_day_label));
            tvTime.setTextColor(Color.parseColor("#1A73E8"));
        } else {
            tvTime.setText(context.getString(R.string.range_divider, startTime, endTime));
        }
        tvNote.setText(note);


        // внешний вид самого контейнера
        this.setRadius(24f); // Округление углов
        this.setCardElevation(8f); // Тень
        this.setUseCompatPadding(true); // Отступы для тени
    }

    public void setOnDeleteClickListener(View.OnClickListener listener) {
        btnDeleteTask.setOnClickListener(listener);
    }
}