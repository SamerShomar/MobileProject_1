package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.User;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.card.MaterialCardView;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvWelcome, tvTotalTasks, tvHighPriority;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();

        tvWelcome = findViewById(R.id.tvWelcome);
        tvTotalTasks = findViewById(R.id.tvTotalTasks);
        tvHighPriority = findViewById(R.id.tvHighPriority);

        setupUser();
        setupStats();
        setupCategories();

        findViewById(R.id.ivProfileIcon).setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupStats(); // Refresh stats when returning to dashboard
    }

    private void setupUser() {
        User user = dbHelper.getUserById(userId);
        if (user != null) {
            tvWelcome.setText("Welcome, " + user.getName() + "!");
        }
    }

    private void setupStats() {
        int total = dbHelper.getTaskCount(userId, null, null);
        int highPriority = dbHelper.getTaskCount(userId, "High", null);
        
        tvTotalTasks.setText(String.valueOf(total));
        tvHighPriority.setText(String.valueOf(highPriority));
    }

    private void setupCategories() {
        findViewById(R.id.cardWork).setOnClickListener(v -> openCategory("Work"));
        findViewById(R.id.cardStudy).setOnClickListener(v -> openCategory("Study"));
        findViewById(R.id.cardPersonal).setOnClickListener(v -> openCategory("Personal"));
        findViewById(R.id.cardHealth).setOnClickListener(v -> openCategory("Health"));
    }

    private void openCategory(String category) {
        Intent intent = new Intent(DashboardActivity.this, TaskListActivity.class);
        intent.putExtra("CATEGORY", category);
        startActivity(intent);
    }
}
