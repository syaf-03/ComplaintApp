package com.example.complaintapp;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Button;
import android.content.Intent;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class AdminComplaintAdapter
        extends RecyclerView.Adapter<AdminComplaintAdapter.ViewHolder> {

    List<Complaint> list;

    public AdminComplaintAdapter(List<Complaint> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_complaint, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {

        Complaint c = list.get(pos);

        // 🏢 BLOCK
        if (c.block != null && !c.block.isEmpty()) {
            h.txtBlock.setText("Block: " + c.block);
            h.txtBlock.setVisibility(View.VISIBLE);
        } else {
            h.txtBlock.setVisibility(View.GONE);
        }

        // 📝 TITLE & DESC
        h.txtTitle.setText(c.title);
        h.txtDesc.setText(c.description);

        // 🖼 IMAGE
        if (c.imageBase64 != null) {
            byte[] bytes = Base64.decode(c.imageBase64, Base64.DEFAULT);
            Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            h.img.setImageBitmap(bmp);
        } else {
            h.img.setImageDrawable(null);
        }

        // 🔽 STATUS SPINNER
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                h.itemView.getContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Pending", "In Progress", "Completed"}
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        h.spinner.setAdapter(adapter);

        if (c.status != null) {
            int index = adapter.getPosition(c.status);
            if (index >= 0) {
                h.spinner.setSelection(index);
            }
        }

        h.spinner.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    boolean first = true;

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id) {

                        if (first) {
                            first = false;
                            return;
                        }

                        String newStatus =
                                parent.getItemAtPosition(position).toString();

                        FirebaseFirestore.getInstance()
                                .collection("complaints")
                                .document(c.id)
                                .update("status", newStatus);
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );

        // 💬 CHAT
        h.btnChat.setOnClickListener(v -> {

            if (c.id == null) {
                Toast.makeText(
                        v.getContext(),
                        "Complaint ID missing",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            Intent i = new Intent(v.getContext(), ChatActivity.class);
            i.putExtra("complaintId", c.id);
            v.getContext().startActivity(i);
        });

        // 🗑 DELETE
        h.btnDelete.setOnClickListener(v -> {

            FirebaseFirestore.getInstance()
                    .collection("complaints")
                    .document(c.id)
                    .delete()
                    .addOnSuccessListener(unused -> {
                        list.remove(pos);
                        notifyItemRemoved(pos);
                        Toast.makeText(
                                v.getContext(),
                                "Complaint deleted",
                                Toast.LENGTH_SHORT
                        ).show();
                    });
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // ================= VIEW HOLDER =================
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtBlock, txtTitle, txtDesc;
        Spinner spinner;
        Button btnChat, btnDelete;
        ImageView img;

        ViewHolder(View v) {
            super(v);
            txtBlock = v.findViewById(R.id.txtBlock);
            txtTitle = v.findViewById(R.id.txtTitle);
            txtDesc = v.findViewById(R.id.txtDesc);
            spinner = v.findViewById(R.id.spinnerStatus);
            btnChat = v.findViewById(R.id.btnChat);
            btnDelete = v.findViewById(R.id.btnDelete);
            img = v.findViewById(R.id.img);
        }
    }
}



