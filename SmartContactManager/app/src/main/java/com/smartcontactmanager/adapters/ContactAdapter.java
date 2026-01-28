package com.smartcontactmanager.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smartcontactmanager.R;
import com.smartcontactmanager.activity.ContactDetailActivity;
import com.smartcontactmanager.activity.ContactListActivity;
import com.smartcontactmanager.database.DBHelper;
import com.smartcontactmanager.models.Contact;

import java.util.ArrayList;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {

    private final ContactListActivity context;
    private final ArrayList<Contact> contactList;
    private final DBHelper dbHelper;
    private final String action;

    public ContactAdapter(ContactListActivity context, ArrayList<Contact> contactList, String action) {
        this.context = context;
        this.contactList = contactList;
        this.dbHelper = new DBHelper(context);
        this.action = action;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.row_contact, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Contact contact = contactList.get(position);
        holder.tvName.setText(contact.name);
        holder.tvPhone.setText(contact.phone);

        // Set favorite star
        if (contact.isFavorite) {
            holder.btnFavorite.setImageResource(R.drawable.ic_star_filled);
        } else {
            holder.btnFavorite.setImageResource(R.drawable.ic_star_border);
        }

        // Handle favorite click
        holder.btnFavorite.setOnClickListener(v -> {
            contact.isFavorite = !contact.isFavorite;
            dbHelper.updateContactFavoriteStatus(contact.id, contact.isFavorite);
            context.refreshList(); // Refresh the list in the activity
        });

        // Handle main action button visibility and click
        switch (action) {
            case "call":
                holder.btnAction.setVisibility(View.VISIBLE);
                holder.btnDelete.setVisibility(View.GONE);
                holder.btnAction.setImageResource(R.drawable.ic_call);
                holder.btnAction.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + contact.phone));
                    context.startActivity(intent);
                });
                break;
            case "message":
                holder.btnAction.setVisibility(View.VISIBLE);
                holder.btnDelete.setVisibility(View.GONE);
                holder.btnAction.setImageResource(R.drawable.ic_dashboard_message);
                holder.btnAction.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_SENDTO);
                    intent.setData(Uri.parse("smsto:" + contact.phone));
                    context.startActivity(intent);
                });
                break;
            default: // "view" action
                holder.btnAction.setVisibility(View.GONE);
                holder.btnDelete.setVisibility(View.VISIBLE);
                holder.btnDelete.setOnClickListener(v -> {
                    dbHelper.deleteContact(contact.id);
                    context.refreshList();
                });
                break;
        }

        // Handle item click to view details
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ContactDetailActivity.class);
            intent.putExtra("contact_id", contact.id);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return contactList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPhone;
        ImageButton btnFavorite, btnAction, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
            btnAction = itemView.findViewById(R.id.btnAction);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
