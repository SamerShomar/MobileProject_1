package com.example.myapplication.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
        void onEditClick(Task task);
        void onDeleteClick(Task task);
    }

    public TaskAdapter(List<Task> taskList, OnTaskClickListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_task_item, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvDueDate.setText("Due: " + task.getDueDate());
        holder.tvPriority.setText(task.getPriority());

        // Color coding for priority
        if ("High".equalsIgnoreCase(task.getPriority())) {
            holder.tvPriority.setBackgroundColor(Color.parseColor("#FFCDD2")); // Light Red
            holder.tvPriority.setTextColor(Color.RED);
        } else if ("Medium".equalsIgnoreCase(task.getPriority())) {
            holder.tvPriority.setBackgroundColor(Color.parseColor("#FFF9C4")); // Light Yellow
            holder.tvPriority.setTextColor(Color.parseColor("#FBC02D"));
        } else {
            holder.tvPriority.setBackgroundColor(Color.parseColor("#C8E6C9")); // Light Green
            holder.tvPriority.setTextColor(Color.GREEN);
        }

        holder.itemView.setOnClickListener(v -> listener.onTaskClick(task));
        holder.ivEdit.setOnClickListener(v -> listener.onEditClick(task));
        holder.ivDelete.setOnClickListener(v -> listener.onDeleteClick(task));
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDueDate, tvPriority;
        ImageView ivEdit, ivDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvPriority = itemView.findViewById(R.id.tvPriorityBadge);
            ivEdit = itemView.findViewById(R.id.ivEdit);
            ivDelete = itemView.findViewById(R.id.ivDelete);
        }
    }
}
