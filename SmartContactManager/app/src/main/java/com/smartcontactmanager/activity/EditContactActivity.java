package com.smartcontactmanager.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.smartcontactmanager.R;
import com.smartcontactmanager.database.DBHelper;
import com.smartcontactmanager.models.Contact;

public class EditContactActivity extends AppCompatActivity {

    private EditText etName, etPhone, etEmail;
    private Button btnUpdate;
    private DBHelper dbHelper;
    private int contactId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_contact);

        dbHelper = new DBHelper(this);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        btnUpdate = findViewById(R.id.btnUpdate);

        contactId = getIntent().getIntExtra("contact_id", -1);

        if (contactId != -1) {
            Contact contact = dbHelper.getContactById(contactId);
            if (contact != null) {
                etName.setText(contact.name);
                etPhone.setText(contact.phone);
                etEmail.setText(contact.email);
            }
        }

        btnUpdate.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String email = etEmail.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Please fill name and phone", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.updateContact(contactId, name, phone, email);
                Toast.makeText(this, "Contact Updated", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
