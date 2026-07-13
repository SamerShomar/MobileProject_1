package com.example.myapplication.models;

import android.os.Parcel;
import android.os.Parcelable;

public class Task implements Parcelable {
    private int taskId;
    private int userId;
    private String title;
    private String category;
    private String priority;
    private String dueDate;
    private String notes;
    private String locationAddress;

    public Task() {}

    public Task(int taskId, int userId, String title, String category, String priority, String dueDate, String notes, String locationAddress) {
        this.taskId = taskId;
        this.userId = userId;
        this.title = title;
        this.category = category;
        this.priority = priority;
        this.dueDate = dueDate;
        this.notes = notes;
        this.locationAddress = locationAddress;
    }

    protected Task(Parcel in) {
        taskId = in.readInt();
        userId = in.readInt();
        title = in.readString();
        category = in.readString();
        priority = in.readString();
        dueDate = in.readString();
        notes = in.readString();
        locationAddress = in.readString();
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

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(taskId);
        dest.writeInt(userId);
        dest.writeString(title);
        dest.writeString(category);
        dest.writeString(priority);
        dest.writeString(dueDate);
        dest.writeString(notes);
        dest.writeString(locationAddress);
    }

    // Getters and Setters
    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getLocationAddress() { return locationAddress; }
    public void setLocationAddress(String locationAddress) { this.locationAddress = locationAddress; }
}
