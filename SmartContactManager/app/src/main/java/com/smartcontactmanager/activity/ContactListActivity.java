package com.smartcontactmanager.activity;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.smartcontactmanager.R;
import com.smartcontactmanager.adapters.ContactAdapter;
import com.smartcontactmanager.database.DBHelper;
import com.smartcontactmanager.database.SessionManager;
import com.smartcontactmanager.models.Contact;

import java.util.ArrayList;
import java.util.stream.Collectors;

public class ContactListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private DBHelper dbHelper;
    private SessionManager sessionManager;
    private ArrayList<Contact> allContacts;
    private ArrayList<Contact> filteredContacts;
    private ContactAdapter contactAdapter;
    private ChipGroup chipGroup;
    private Chip chipAll, chipFavorites;
    private String action;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_list);

        recyclerView = findViewById(R.id.recyclerView);
        dbHelper = new DBHelper(this);
        sessionManager = new SessionManager(this);

        chipGroup = findViewById(R.id.chipGroup);
        chipAll = findViewById(R.id.chipAll);
        chipFavorites = findViewById(R.id.chipFavorites);

        action = getIntent().getStringExtra("action");
        if (action == null) {
            action = "view"; // Default action
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        chipAll.setChecked(true);

        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            refreshList();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    public void refreshList() {
        int userId = sessionManager.getUserId();
        if (userId != -1) {
            allContacts = dbHelper.getAllContacts(userId);
            if (chipFavorites.isChecked()) {
                filteredContacts = allContacts.stream()
                        .filter(c -> c.isFavorite)
                        .collect(Collectors.toCollection(ArrayList::new));
            } else {
                filteredContacts = new ArrayList<>(allContacts);
            }
            updateAdapter();
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateAdapter() {
        contactAdapter = new ContactAdapter(this, filteredContacts, action);
        recyclerView.setAdapter(contactAdapter);
    }
}
