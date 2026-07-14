package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Task;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.util.Calendar;

public class AddEditTaskActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etDueDate, etLocation, etNotes;
    private Spinner spinnerCategory, spinnerPriority;
    private Button btnSave;
    private ImageButton btnScanOCR;
    private TextView tvFormTitle;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private Task existingTask;
    private boolean isEditMode = false;
    private int userId;

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    Bitmap imageBitmap = (Bitmap) extras.get("data");
                    if (imageBitmap != null) {
                        recognizeText(imageBitmap);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();

        etTitle = findViewById(R.id.etTaskTitle);
        etDueDate = findViewById(R.id.etDueDate);
        etLocation = findViewById(R.id.etLocation);
        etNotes = findViewById(R.id.etNotes);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        btnSave = findViewById(R.id.btnSaveTask);
        btnScanOCR = findViewById(R.id.btnScanOCR);
        tvFormTitle = findViewById(R.id.tvFormTitle);

        // Initialize Spinners
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(this,
                R.array.categories_array, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.priority_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        etDueDate.setOnClickListener(v -> showDatePicker());
        btnScanOCR.setOnClickListener(v -> {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraLauncher.launch(takePictureIntent);
        });

        // Check if we are editing
        if (getIntent().hasExtra("TASK_OBJECT")) {
            isEditMode = true;
            existingTask = getIntent().getParcelableExtra("TASK_OBJECT");
            populateFields();
            tvFormTitle.setText("Edit Task");
        } else {
            // Pre-select category if passed from TaskList
            String category = getIntent().getStringExtra("CATEGORY");
            if (category != null) {
                setSpinnerValue(spinnerCategory, category);
            }
        }

        btnSave.setOnClickListener(v -> saveTask());
    }

    private void populateFields() {
        etTitle.setText(existingTask.getTitle());
        etDueDate.setText(existingTask.getDueDate());
        etLocation.setText(existingTask.getLocationAddress());
        etNotes.setText(existingTask.getNotes());
        setSpinnerValue(spinnerCategory, existingTask.getCategory());
        setSpinnerValue(spinnerPriority, existingTask.getPriority());
    }

    private void setSpinnerValue(Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        if (adapter != null) {
            int position = adapter.getPosition(value);
            if (position >= 0) {
                spinner.setSelection(position);
            }
        }
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> etDueDate.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1),
                year, month, day);
        datePickerDialog.show();
    }

    private void recognizeText(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    String resultText = visionText.getText();
                    if (!resultText.isEmpty()) {
                        String currentNotes = etNotes.getText().toString();
                        etNotes.setText(currentNotes + (currentNotes.isEmpty() ? "" : "\n") + resultText);
                        Toast.makeText(this, "Text extracted successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "No text found in image", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "OCR failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String date = etDueDate.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        
        Object selectedCategory = spinnerCategory.getSelectedItem();
        Object selectedPriority = spinnerPriority.getSelectedItem();
        
        String category = selectedCategory != null ? selectedCategory.toString() : "";
        String priority = selectedPriority != null ? selectedPriority.toString() : "";

        if (title.isEmpty()) {
            Toast.makeText(this, "Title is required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isEditMode) {
            existingTask.setTitle(title);
            existingTask.setDueDate(date);
            existingTask.setLocationAddress(location);
            existingTask.setNotes(notes);
            existingTask.setCategory(category);
            existingTask.setPriority(priority);
            dbHelper.updateTask(existingTask);
            Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
        } else {
            Task newTask = new Task(0, userId, title, category, priority, date, notes, location);
            dbHelper.addTask(newTask);
            Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("title", etTitle.getText().toString());
        outState.putString("notes", etNotes.getText().toString());
        outState.putString("location", etLocation.getText().toString());
        outState.putString("date", etDueDate.getText().toString());
        outState.putInt("category_pos", spinnerCategory.getSelectedItemPosition());
        outState.putInt("priority_pos", spinnerPriority.getSelectedItemPosition());
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        etTitle.setText(savedInstanceState.getString("title"));
        etNotes.setText(savedInstanceState.getString("notes"));
        etLocation.setText(savedInstanceState.getString("location"));
        etDueDate.setText(savedInstanceState.getString("date"));
        spinnerCategory.setSelection(savedInstanceState.getInt("category_pos"));
        spinnerPriority.setSelection(savedInstanceState.getInt("priority_pos"));
    }
}
