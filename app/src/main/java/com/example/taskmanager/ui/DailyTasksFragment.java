package com.example.taskmanager.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.example.taskmanager.R;
import com.example.taskmanager.db.model.Task;
import com.example.taskmanager.viewmodel.TaskViewModel;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DailyTasksFragment extends Fragment {
    private LinearLayout tasksListContainer;
    private LinearLayout daysContainer;
    private HorizontalScrollView calendarScrollView;
    private TaskViewModel viewModel; // Добавляем ViewModel

    private String selectedData;
    private int currentMonthIndex;
    private String[] monthNames;
    private int[] monthDays = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};

    public DailyTasksFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_daily_tasks, container, false);
        tasksListContainer = view.findViewById(R.id.tasksListContainer);
        daysContainer = view.findViewById(R.id.daysContainer);
        calendarScrollView = view.findViewById(R.id.daysScrollView);
        monthNames = getResources().getStringArray(R.array.month_names);

        Calendar calendar = Calendar.getInstance();
        currentMonthIndex = calendar.get(Calendar.MONTH);
        int realDay = calendar.get(Calendar.DAY_OF_MONTH);
        selectedData = String.format(Locale.getDefault(), "%02d.%02d.2026", realDay, currentMonthIndex + 1);

        setupMonthSwitcher(view);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);
        viewModel.setCurrentSelectedDate(selectedData);
        viewModel.allTasks.observe(getViewLifecycleOwner(), new Observer<List<Task>>() {
            @Override
            public void onChanged(List<Task> tasks) {
                String date = viewModel.getCurrentSelectedDate();
                if (date != null) {
                    viewModel.loadTasksForDate(date);
                }
            }
        });

        if (selectedData != null) {
            viewModel.setCurrentSelectedDate(selectedData);
            viewModel.loadTasksForDate(selectedData);
        }

        viewModel.filteredTasks.observe(getViewLifecycleOwner(), new Observer<List<Task>>() {
            @Override
            public void onChanged(List<Task> tasks) {
                renderTasks(tasks);
            }
        });
        initCalendar(monthDays[currentMonthIndex], currentMonthIndex + 1);
    }

    private void renderTasks(List<Task> tasks) {
        tasksListContainer.removeAllViews();
        for (final Task t : tasks) {
            String displayStart = t.getStartTime();
            String displayEnd = t.getEndTime();

            if (t.getStartDate() != null && !t.getStartDate().equals(selectedData)) {
                displayStart  = getString(R.string.time_from, t.getStartDate().substring(0, 5), t.getStartTime());
            }
            if (t.getEndDate() != null && !t.getEndDate().equals(selectedData)) {
                displayEnd = getString(R.string.time_to, t.getEndDate().substring(0,5), t.getEndTime());
            }

            TaskCard card = new TaskCard(getContext(), t.getName(), displayStart, displayEnd, t.getNote());
            card.setOnDeleteClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    viewModel.delete(t);
                    viewModel.loadTasksForDate(selectedData);
                }
            });
            tasksListContainer.addView(card);
        }
    }

    private void onDateSelected(String date) {
        this.selectedData = date;
        viewModel.loadTasksForDate(date);
    }

    private void initCalendar(int daysInMonth, int monthNumber) {
        daysContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(getContext());

        for (int i = 1; i <= daysInMonth; i++) {
            View dayView = inflater.inflate(R.layout.item_day, daysContainer, false);
            TextView tvDate = dayView.findViewById(R.id.tvDate);
            TextView tvDayName = dayView.findViewById(R.id.tvDayName);

            tvDate.setText(String.valueOf(i));
            tvDayName.setText(monthNames[currentMonthIndex]);


            final String fullDate = String.format(Locale.getDefault(), "%02d.%02d.2026", i, monthNumber);

            if (selectedData.equals(fullDate)) {
                dayView.setActivated(true);
                onDateSelected(fullDate);

                dayView.post(new Runnable() {
                    @Override
                    public void run() {
                        int scrollX = dayView.getLeft() - (calendarScrollView.getWidth() / 2) + (dayView.getWidth() / 2);
                        calendarScrollView.smoothScrollTo(scrollX, 0);
                    }
                });
            }

            dayView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    for (int j = 0; j < daysContainer.getChildCount(); j++) {
                        daysContainer.getChildAt(j).setActivated(false);
                    }
                    v.setActivated(true);
                    onDateSelected(fullDate);
                }
            });
            daysContainer.addView(dayView);
        }
    }

    private void setupMonthSwitcher(View view) {
        TextView tvMonth = view.findViewById(R.id.tvCurrentMonth);
        ImageButton btnPrev = view.findViewById(R.id.btnPrevMonth);
        ImageButton btnNext = view.findViewById(R.id.btnNextMonth);

        tvMonth.setText(getString(R.string.month_year_format, monthNames[currentMonthIndex]));

        btnPrev.setOnClickListener(v -> {
            if (currentMonthIndex > 0) {
                currentMonthIndex--;
                updateCalendar(tvMonth);
            }
        });

        btnNext.setOnClickListener(v -> {
            if (currentMonthIndex < 11) {
                currentMonthIndex++;
                updateCalendar(tvMonth);
            }
        });
    }

    private void updateCalendar(TextView tvMonth) {
        tvMonth.setText(getString(R.string.month_year_format, monthNames[currentMonthIndex]));
        initCalendar(monthDays[currentMonthIndex], currentMonthIndex + 1);
    }
}