package com.smartcontactmanager.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.smartcontactmanager.R;
import com.smartcontactmanager.database.SessionManager;

public class HomeActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        sessionManager = new SessionManager(this);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        MaterialCardView cardAddContact = findViewById(R.id.cardAddContact);
        MaterialCardView cardViewContacts = findViewById(R.id.cardViewContacts);
        MaterialCardView cardBulkCall = findViewById(R.id.cardBulkCall);
        MaterialCardView cardBulkMessage = findViewById(R.id.cardBulkMessage);
        MaterialCardView cardProfile = findViewById(R.id.cardProfile);
        MaterialCardView cardLogout = findViewById(R.id.cardLogout);

        String userEmail = sessionManager.getUserEmail();
        if (userEmail != null) {
            tvWelcome.setText("Welcome, " + userEmail);
        }

        cardAddContact.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, AddContactActivity.class));
        });

        cardViewContacts.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ContactListActivity.class);
            intent.putExtra("action", "view");
            startActivity(intent);
        });

        cardBulkCall.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ContactListActivity.class);
            intent.putExtra("action", "call");
            startActivity(intent);
        });

        cardBulkMessage.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ContactListActivity.class);
            intent.putExtra("action", "message");
            startActivity(intent);
        });

        cardProfile.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
        });

        cardLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
            Intent intent = new Intent(HomeActivity.this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
