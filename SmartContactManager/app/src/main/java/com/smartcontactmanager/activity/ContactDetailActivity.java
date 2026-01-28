package com.smartcontactmanager.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.smartcontactmanager.R;
import com.smartcontactmanager.database.DBHelper;
import com.smartcontactmanager.models.Contact;

public class ContactDetailActivity extends AppCompatActivity {

    private TextView tvContactName, tvContactPhone, tvContactEmail;
    private MaterialButton btnEditContact, btnDeleteContact;
    private DBHelper dbHelper;
    private int contactId;
    private String phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_detail);

        dbHelper = new DBHelper(this);
        tvContactName = findViewById(R.id.tvContactName);
        tvContactPhone = findViewById(R.id.tvContactPhone);
        tvContactEmail = findViewById(R.id.tvContactEmail);
        btnEditContact = findViewById(R.id.btnEditContact);
        btnDeleteContact = findViewById(R.id.btnDeleteContact);

        contactId = getIntent().getIntExtra("contact_id", -1);

        if (contactId != -1) {
            Contact contact = dbHelper.getContactById(contactId);
            if (contact != null) {
                tvContactName.setText(contact.name);
                tvContactPhone.setText(contact.phone);
                tvContactEmail.setText(contact.email);
                phoneNumber = contact.phone; // Store the phone number
            }
        }

        // Add click listener to the phone number TextView
        tvContactPhone.setOnClickListener(v -> {
            if (phoneNumber != null && !phoneNumber.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phoneNumber));
                startActivity(intent);
            }
        });

        btnEditContact.setOnClickListener(v -> {
            Intent intent = new Intent(ContactDetailActivity.this, EditContactActivity.class);
            intent.putExtra("contact_id", contactId);
            startActivity(intent);
        });

        btnDeleteContact.setOnClickListener(v -> {
            dbHelper.deleteContact(contactId);
            Toast.makeText(this, "Contact Deleted", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (contactId != -1) {
            Contact contact = dbHelper.getContactById(contactId);
            if (contact != null) {
                tvContactName.setText(contact.name);
                tvContactPhone.setText(contact.phone);
                tvContactEmail.setText(contact.email);
                phoneNumber = contact.phone; // Update phone number on resume
            }
        }
    }
}
