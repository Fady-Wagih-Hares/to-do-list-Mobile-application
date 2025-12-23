package com.example.myapplication;

import android.os.Parcel;
import android.os.Parcelable;

public class Task implements Parcelable {
    private long id;
    private String description;
    private boolean isCompleted;
    private String date;
    private String time;
    private boolean hasReminder;

    public Task(String description, boolean isCompleted) {
        this.id = -1;
        this.description = description;
        this.isCompleted = isCompleted;
        this.date = "";
        this.time = "";
        this.hasReminder = false;
    }

    public Task(long id, String description, boolean isCompleted, String date, String time, boolean hasReminder) {
        this.id = id;
        this.description = description;
        this.isCompleted = isCompleted;
        this.date = date;
        this.time = time;
        this.hasReminder = hasReminder;
    }

    protected Task(Parcel in) {
        id = in.readLong();
        description = in.readString();
        isCompleted = in.readByte() != 0;
        date = in.readString();
        time = in.readString();
        hasReminder = in.readByte() != 0;
    }

    public static final Creator<Task> CREATOR = new Creator<Task>() {
        @Override
        public Task createFromParcel(Parcel in) {
            return new Task(in);
        }

        @Override
        public Task[] newArray(int size) {
            return new Task[size];
        }
    };

    public long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public boolean hasReminder() {
        return hasReminder;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setHasReminder(boolean hasReminder) {
        this.hasReminder = hasReminder;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(id);
        parcel.writeString(description);
        parcel.writeByte((byte) (isCompleted ? 1 : 0));
        parcel.writeString(date);
        parcel.writeString(time);
        parcel.writeByte((byte) (hasReminder ? 1 : 0));
    }
}
