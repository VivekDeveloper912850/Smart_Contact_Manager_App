package com.smartcontactmanager.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.button.MaterialButton;
import com.smartcontactmanager.R;
import com.smartcontactmanager.database.DBHelper;
import com.smartcontactmanager.database.SessionManager;
import com.smartcontactmanager.models.User;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvPhone, tvGender;
    private MaterialButton btnLogout;
    private DBHelper dbHelper;
    private SessionManager sessionManager;
    private CircleImageView profileImage;
    private Toolbar toolbar;
    private CollapsingToolbarLayout toolbarLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DBHelper(this);
        sessionManager = new SessionManager(this);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        toolbarLayout = findViewById(R.id.toolbar_layout);

        profileImage = findViewById(R.id.profile_image);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvGender = findViewById(R.id.tvGender);
        btnLogout = findViewById(R.id.btnLogout);

        String userEmail = sessionManager.getUserEmail();

        if (userEmail != null) {
            User user = dbHelper.getUserByEmail(userEmail);
            if (user != null) {
                toolbarLayout.setTitle(user.name);
                tvName.setText(user.name);
                tvEmail.setText(user.email);
                tvPhone.setText("Phone: " + user.phone);
                tvGender.setText("Gender: " + user.gender);
            }
        }

        btnLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
            Intent intent = new Intent(ProfileActivity.this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
