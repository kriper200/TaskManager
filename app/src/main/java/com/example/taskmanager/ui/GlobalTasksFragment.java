package com.example.taskmanager.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

import java.util.List;

public class GlobalTasksFragment extends Fragment {

    private LinearLayout globalTasksContainer;
    private TaskViewModel viewModel;

    public GlobalTasksFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_global_tasks, container, false);
        globalTasksContainer = view.findViewById(R.id.globalTasksContainer);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        viewModel.allTasks.observe(getViewLifecycleOwner(), new Observer<List<Task>>() {
            @Override
            public void onChanged(List<Task> tasks) {
                renderTasks(tasks);
            }
        });

        viewModel.loadTasks();
    }
    private void renderTasks(List<Task> allTasks) {
        globalTasksContainer.removeAllViews();

        if (allTasks.isEmpty()) {
            TextView emptyText = new TextView(getContext());
            emptyText.setText(getString(R.string.empty_tasks_message));
            emptyText.setGravity(android.view.Gravity.CENTER);
            globalTasksContainer.addView(emptyText);
            return;
        }

        String lastDate = "";
        for (final Task t : allTasks) {
            String headerText = t.getStartDate();

            if (t.getEndDate() != null && !t.getEndDate().equals(t.getStartDate()) && !t.getEndDate().isEmpty()) {
                headerText = getString(R.string.range_divider, t.getStartDate(), t.getEndDate());
            }

            if (!headerText.equals(lastDate)) {
                lastDate = headerText;
                addDateHeader(headerText);
            }

            TaskCard card = new TaskCard(
                    getContext(),
                    t.getName(),
                    t.getStartTime(),
                    t.getEndTime(),
                    t.getNote());

            card.setOnDeleteClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    viewModel.delete(t);
                }
            });
            globalTasksContainer.addView(card);
        }
    }

    private void addDateHeader(String date) {
        TextView tvDate = new TextView(getContext());
        tvDate.setText(date);
        tvDate.setTextSize(18);
        tvDate.setPadding(10, 20, 10, 10);
        tvDate.setTextColor(android.graphics.Color.GRAY);
        tvDate.setTypeface(null, android.graphics.Typeface.BOLD);
        globalTasksContainer.addView(tvDate);
    }
}