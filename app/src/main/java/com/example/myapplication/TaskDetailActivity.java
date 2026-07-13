package com.example.myapplication;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Task;

public class TaskDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvCategory, tvPriority, tvDueDate, tvLocation, tvNotes;
    private Button btnShare, btnMaps, btnEdit, btnDelete;
    private Task task;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        dbHelper = new DatabaseHelper(this);

        tvTitle = findViewById(R.id.tvDetailTitle);
        tvCategory = findViewById(R.id.tvDetailCategory);
        tvPriority = findViewById(R.id.tvDetailPriority);
        tvDueDate = findViewById(R.id.tvDetailDueDate);
        tvLocation = findViewById(R.id.tvDetailLocation);
        tvNotes = findViewById(R.id.tvDetailNotes);

        btnShare = findViewById(R.id.btnShareTask);
        btnMaps = findViewById(R.id.btnViewLocation);
        btnEdit = findViewById(R.id.btnEditTask);
        btnDelete = findViewById(R.id.btnDeleteTask);

        task = getIntent().getParcelableExtra("TASK_OBJECT");

        if (task != null) {
            displayTaskDetails();
        }

        btnShare.setOnClickListener(v -> shareTask());
        btnMaps.setOnClickListener(v -> viewOnMaps());
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(TaskDetailActivity.this, AddEditTaskActivity.class);
            intent.putExtra("TASK_OBJECT", task);
            startActivity(intent);
            finish(); // Finish this so we don't come back to old data
        });
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void displayTaskDetails() {
        tvTitle.setText(task.getTitle());
        tvCategory.setText(task.getCategory());
        tvPriority.setText(task.getPriority());
        tvDueDate.setText(task.getDueDate());
        tvLocation.setText(task.getLocationAddress());
        tvNotes.setText(task.getNotes());
    }

    private void shareTask() {
        String shareBody = "Task: " + task.getTitle() + 
                          "\nDue: " + task.getDueDate() + 
                          "\nNotes: " + task.getNotes();
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "PriorityVault Task");
        intent.putExtra(Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(intent, "Share Task via"));
    }

    private void viewOnMaps() {
        String address = task.getLocationAddress();
        if (address == null || address.isEmpty()) {
            Toast.makeText(this, "No location provided", Toast.LENGTH_SHORT).show();
            return;
        }
        Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(address));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            // Fallback for browsers or other map apps
            startActivity(new Intent(Intent.ACTION_VIEW, gmmIntentUri));
        }
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteTask(task.getTaskId());
                    Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
