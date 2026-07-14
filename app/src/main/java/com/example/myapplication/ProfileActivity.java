package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.User;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivProfile;
    private TextInputEditText etName, etPhone, etBirthdate, etPassword;
    private Button btnUpdate;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;
    private Uri selectedImageUri;

    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri contentUri = result.getData().getData();
                    if (contentUri != null) {
                        try {
                            // Load image from gallery and save it locally for permanent access
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), contentUri);
                            selectedImageUri = saveImageToInternalStorage(bitmap);
                            ivProfile.setImageURI(selectedImageUri);
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> captureImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    Bitmap imageBitmap = (Bitmap) extras.get("data");
                    if (imageBitmap != null) {
                        ivProfile.setImageBitmap(imageBitmap);
                        // Save the captured image to a file and get the Uri
                        selectedImageUri = saveImageToInternalStorage(imageBitmap);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        int userId = sessionManager.getUserId();

        ivProfile = findViewById(R.id.ivProfileImage);
        etName = findViewById(R.id.etProfileName);
        etPhone = findViewById(R.id.etProfilePhone);
        etBirthdate = findViewById(R.id.etProfileBirthdate);
        etPassword = findViewById(R.id.etProfilePassword);
        btnUpdate = findViewById(R.id.btnUpdateProfile);

        currentUser = dbHelper.getUserById(userId);
        if (currentUser != null) {
            loadUserData();
        }

        findViewById(R.id.fabEditPhoto).setOnClickListener(v -> showImagePickerDialog());
        etBirthdate.setOnClickListener(v -> showDatePicker());
        btnUpdate.setOnClickListener(v -> updateProfile());
    }

    private void loadUserData() {
        etName.setText(currentUser.getName());
        etPhone.setText(currentUser.getPhone());
        etBirthdate.setText(currentUser.getBirthdate());
        
        String imageUriStr = currentUser.getProfileImageUri();
        if (imageUriStr != null && !imageUriStr.isEmpty()) {
            try {
                ivProfile.setImageURI(Uri.parse(imageUriStr));
            } catch (Exception e) {
                e.printStackTrace();
                ivProfile.setImageResource(android.R.drawable.ic_menu_myplaces);
            }
        }
    }

    private void showImagePickerDialog() {
        String[] options = {"Gallery", "Camera"};
        new AlertDialog.Builder(this)
                .setTitle("Select Profile Image")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        pickImageLauncher.launch(intent);
                    } else {
                        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        captureImageLauncher.launch(intent);
                    }
                })
                .show();
    }

    private Uri saveImageToInternalStorage(Bitmap bitmap) {
        File directory = new File(getFilesDir(), "profile_images");
        if (!directory.exists()) {
            directory.mkdirs();
        }
        File file = new File(directory, "profile_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            return Uri.fromFile(file);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> etBirthdate.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1),
                year, month, day);
        datePickerDialog.show();
    }

    private void updateProfile() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String birthdate = etBirthdate.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        currentUser.setName(name);
        currentUser.setPhone(phone);
        currentUser.setBirthdate(birthdate);
        if (selectedImageUri != null) {
            currentUser.setProfileImageUri(selectedImageUri.toString());
        }
        if (!password.isEmpty()) {
            currentUser.setPassword(password);
        }

        int result = dbHelper.updateUser(currentUser);
        if (result > 0) {
            Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show();
        }
    }
}
