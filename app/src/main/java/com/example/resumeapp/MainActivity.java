package com.example.resumeapp;

import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPhone, etEducation, etSkills, etExperience;
    private Button btnGenerate, btnSave, btnLoad;
    private TextView tvResume;
    private String loggedInEmail;
    private ResumeDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();

        dbHelper = new ResumeDatabaseHelper(this); // This line caused the error
        loggedInEmail = getIntent().getStringExtra("user_email");

        btnGenerate.setOnClickListener(view -> generateResume());
        btnSave.setOnClickListener(view -> saveResume());
        btnLoad.setOnClickListener(view -> loadResume());
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etEducation = findViewById(R.id.etEducation);
        etSkills = findViewById(R.id.etSkills);
        etExperience = findViewById(R.id.etExperience);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnSave = findViewById(R.id.btnSave);
        btnLoad = findViewById(R.id.btnLoad);
        tvResume = findViewById(R.id.tvResume);
    }

    private void generateResume() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String education = etEducation.getText().toString().trim();
        String skills = etSkills.getText().toString().trim();
        String experience = etExperience.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(phone)) {
            Toast.makeText(this, "Name, Email, and Phone are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder resumeBuilder = new StringBuilder();
        resumeBuilder.append("🎓 RESUME PREVIEW 🎓\n\n");
        resumeBuilder.append("👤 Name: ").append(name).append("\n");
        resumeBuilder.append("📧 Email: ").append(email).append("\n");
        resumeBuilder.append("📱 Phone: ").append(phone).append("\n\n");
        resumeBuilder.append("🎓 Education:\n").append(TextUtils.isEmpty(education) ? "N/A" : education).append("\n\n");
        resumeBuilder.append("💼 Experience:\n").append(TextUtils.isEmpty(experience) ? "N/A" : experience).append("\n\n");
        resumeBuilder.append("🛠 Skills:\n").append(TextUtils.isEmpty(skills) ? "N/A" : skills).append("\n");

        tvResume.setText(resumeBuilder.toString());
    }

    private void saveResume() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String education = etEducation.getText().toString().trim();
        String skills = etSkills.getText().toString().trim();
        String experience = etExperience.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(phone)) {
            Toast.makeText(this, "Name, Email, and Phone are required to save!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isInserted = dbHelper.insertOrUpdateResume(name, email, phone, education, skills, experience);

        if (isInserted) {
            Toast.makeText(this, "Resume saved successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error saving resume!", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadResume() {
        Cursor cursor = dbHelper.getResume();

        if (cursor != null && cursor.moveToFirst()) {
            etName.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            etEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            etPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            etEducation.setText(cursor.getString(cursor.getColumnIndexOrThrow("education")));
            etSkills.setText(cursor.getString(cursor.getColumnIndexOrThrow("skills")));
            etExperience.setText(cursor.getString(cursor.getColumnIndexOrThrow("experience")));
            cursor.close();

            Toast.makeText(this, "Resume loaded!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "No saved resume found!", Toast.LENGTH_SHORT).show();
            if (cursor != null) {
                cursor.close();
            }
        }
    }
}