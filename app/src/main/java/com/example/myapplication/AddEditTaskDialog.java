package com.example.myapplication;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

public class AddEditTaskDialog {

    public interface OnTaskSavedListener {
        void onTaskSaved(Task task);
    }

    private Context context;
    private Task task;
    private OnTaskSavedListener listener;
    private Dialog dialog;

    private TextInputEditText descriptionInput;
    private Button selectDateButton;
    private Button selectTimeButton;
    private TextView selectedDateText;
    private TextView selectedTimeText;
    private CheckBox reminderCheckBox;
    private TextView dialogTitle;

    private String selectedDate = "";
    private String selectedTime = "";

    public AddEditTaskDialog(Context context, Task task, OnTaskSavedListener listener) {
        this.context = context;
        this.task = task;
        this.listener = listener;
    }

    public void show() {
        dialog = new Dialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_add_edit_task, null);
        dialog.setContentView(view);

        dialogTitle = view.findViewById(R.id.dialogTitle);
        descriptionInput = view.findViewById(R.id.taskDescriptionInput);
        selectDateButton = view.findViewById(R.id.selectDateButton);
        selectTimeButton = view.findViewById(R.id.selectTimeButton);
        selectedDateText = view.findViewById(R.id.selectedDateText);
        selectedTimeText = view.findViewById(R.id.selectedTimeText);
        reminderCheckBox = view.findViewById(R.id.reminderCheckBox);
        Button saveButton = view.findViewById(R.id.saveButton);
        Button cancelButton = view.findViewById(R.id.cancelButton);

        if (task != null) {
            dialogTitle.setText("Edit Task");
            descriptionInput.setText(task.getDescription());
            selectedDate = task.getDate();
            selectedTime = task.getTime();
            
            if (selectedDate != null && !selectedDate.isEmpty()) {
                selectedDateText.setText(selectedDate);
            }
            if (selectedTime != null && !selectedTime.isEmpty()) {
                selectedTimeText.setText(selectedTime);
            }
            reminderCheckBox.setChecked(task.hasReminder());
        } else {
            dialogTitle.setText("Add Task");
        }

        selectDateButton.setOnClickListener(v -> showDatePicker());
        selectTimeButton.setOnClickListener(v -> showTimePicker());

        saveButton.setOnClickListener(v -> {
            String description = descriptionInput.getText().toString().trim();
            if (description.isEmpty()) {
                descriptionInput.setError("Please enter a task description");
                return;
            }

            if (task == null) {
                task = new Task(description, false);
            } else {
                task.setDescription(description);
            }

            task.setDate(selectedDate);
            task.setTime(selectedTime);
            task.setHasReminder(reminderCheckBox.isChecked());

            if (listener != null) {
                listener.onTaskSaved(task);
            }

            dialog.dismiss();
        });

        cancelButton.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                context,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    selectedDate = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear);
                    selectedDateText.setText(selectedDate);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                context,
                (view, selectedHour, selectedMinute) -> {
                    selectedTime = String.format("%02d:%02d", selectedHour, selectedMinute);
                    selectedTimeText.setText(selectedTime);
                },
                hour, minute, true
        );
        timePickerDialog.show();
    }
}
