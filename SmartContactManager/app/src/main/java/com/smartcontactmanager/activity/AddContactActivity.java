package com.smartcontactmanager.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.smartcontactmanager.R;
import com.smartcontactmanager.database.DBHelper;
import com.smartcontactmanager.database.SessionManager;

public class AddContactActivity extends AppCompatActivity {

    EditText etName, etPhone, etEmail;
    Button btnSave;
    DBHelper dbHelper;
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_contact);

        // Bind views
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        btnSave = findViewById(R.id.btnSave);

        // Database and session objects
        dbHelper = new DBHelper(this);
        sessionManager = new SessionManager(this);

        btnSave.setOnClickListener(v -> {

            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            int userId = sessionManager.getUserId();

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Please fill name and phone", Toast.LENGTH_SHORT).show();
            } else {
                if (userId != -1) {
                    dbHelper.addContact(name, phone, email, userId);
                    Toast.makeText(this, "Contact Saved", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
