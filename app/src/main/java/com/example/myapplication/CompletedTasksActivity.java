package com.example.myapplication;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CompletedTasksActivity extends AppCompatActivity implements TaskRecyclerAdapter.OnTaskClickListener {

    private RecyclerView recyclerView;
    private TaskRecyclerAdapter adapter;
    private TaskDatabaseHelper dbHelper;
    private List<Task> completedTasks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_completed_tasks);

        dbHelper = new TaskDatabaseHelper(this);

        recyclerView = findViewById(R.id.completedTaskRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        completedTasks = new ArrayList<>();
        adapter = new TaskRecyclerAdapter(completedTasks, this);
        recyclerView.setAdapter(adapter);

        loadCompletedTasks();
    }

    private void loadCompletedTasks() {
        completedTasks.clear();
        completedTasks.addAll(dbHelper.getCompletedTasks());
        adapter.updateTasks(completedTasks);
    }

    @Override
    public void onTaskEdit(Task task) {
    }

    @Override
    public void onTaskDelete(Task task) {
        dbHelper.deleteTask(task.getId());
        NotificationHelper.cancelNotification(this, task.getId());
        loadCompletedTasks();
    }

    @Override
    public void onTaskCheckChanged(Task task, boolean isChecked) {
        task.setCompleted(isChecked);
        dbHelper.updateTask(task);
        loadCompletedTasks();
    }
}
