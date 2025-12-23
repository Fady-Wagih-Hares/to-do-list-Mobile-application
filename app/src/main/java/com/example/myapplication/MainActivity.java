package com.example.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskRecyclerAdapter.OnTaskClickListener {

    private static final int NOTIFICATION_PERMISSION_CODE = 100;

    private RecyclerView recyclerView;
    private TaskRecyclerAdapter adapter;
    private TaskDatabaseHelper dbHelper;
    private List<Task> tasks;
    private FloatingActionButton fabAddTask;
    private FloatingActionButton fabViewCompleted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new TaskDatabaseHelper(this);
        NotificationHelper.createNotificationChannel(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE);
            }
        }

        recyclerView = findViewById(R.id.taskRecyclerView);
        fabAddTask = findViewById(R.id.fabAddTask);
        fabViewCompleted = findViewById(R.id.fabViewCompleted);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        tasks = new ArrayList<>();
        adapter = new TaskRecyclerAdapter(tasks, this);
        recyclerView.setAdapter(adapter);

        loadTasks();

        fabAddTask.setOnClickListener(v -> showAddEditDialog(null));

        fabViewCompleted.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CompletedTasksActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        tasks.clear();
        tasks.addAll(dbHelper.getAllTasks());
        adapter.updateTasks(tasks);
    }

    private void showAddEditDialog(Task task) {
        AddEditTaskDialog dialog = new AddEditTaskDialog(this, task, savedTask -> {
            if (savedTask.getId() == -1) {
                long id = dbHelper.addTask(savedTask);
                savedTask.setId(id);
                
                if (savedTask.hasReminder()) {
                    NotificationHelper.scheduleNotification(this, savedTask);
                }
                
                Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.updateTask(savedTask);
                
                NotificationHelper.cancelNotification(this, savedTask.getId());
                if (savedTask.hasReminder()) {
                    NotificationHelper.scheduleNotification(this, savedTask);
                }
                
                Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
            }
            loadTasks();
        });
        dialog.show();
    }

    @Override
    public void onTaskEdit(Task task) {
        showAddEditDialog(task);
    }

    @Override
    public void onTaskDelete(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteTask(task.getId());
                    NotificationHelper.cancelNotification(this, task.getId());
                    loadTasks();
                    Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onTaskCheckChanged(Task task, boolean isChecked) {
        task.setCompleted(isChecked);
        dbHelper.updateTask(task);
        
        if (isChecked) {
            Toast.makeText(this, "Task completed!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notification permission denied. Reminders won't work.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
