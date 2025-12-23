package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskRecyclerAdapter extends RecyclerView.Adapter<TaskRecyclerAdapter.TaskViewHolder> {

    private List<Task> tasks;
    private OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onTaskEdit(Task task);
        void onTaskDelete(Task task);
        void onTaskCheckChanged(Task task, boolean isChecked);
    }

    public TaskRecyclerAdapter(List<Task> tasks, OnTaskClickListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.task_item_recycler, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);
        holder.bind(task);
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void updateTasks(List<Task> newTasks) {
        this.tasks = newTasks;
        notifyDataSetChanged();
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private CheckBox checkBox;
        private TextView descriptionText;
        private TextView dateTimeText;
        private ImageButton editButton;
        private ImageButton deleteButton;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.taskCheckBox);
            descriptionText = itemView.findViewById(R.id.taskDescription);
            dateTimeText = itemView.findViewById(R.id.taskDateTime);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }

        public void bind(Task task) {
            descriptionText.setText(task.getDescription());
            checkBox.setChecked(task.isCompleted());

            String dateTimeDisplay = "";
            if (task.getDate() != null && !task.getDate().isEmpty()) {
                dateTimeDisplay = task.getDate();
                if (task.getTime() != null && !task.getTime().isEmpty()) {
                    dateTimeDisplay += " " + task.getTime();
                }
            }
            
            if (!dateTimeDisplay.isEmpty()) {
                dateTimeText.setVisibility(View.VISIBLE);
                dateTimeText.setText(dateTimeDisplay);
            } else {
                dateTimeText.setVisibility(View.GONE);
            }

            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onTaskCheckChanged(task, isChecked);
                }
            });

            editButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTaskEdit(task);
                }
            });

            deleteButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTaskDelete(task);
                }
            });
        }
    }
}
