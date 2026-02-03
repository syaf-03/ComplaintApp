package com.example.complaintapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ViewHolder> {

    List<Complaint> list;

    public ComplaintAdapter(List<Complaint> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_complaint, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Complaint c = list.get(pos);

        // 🔥 BLOCK
        if (c.block != null) {
            h.txtBlock.setText("Block: " + c.block);
            h.txtBlock.setVisibility(View.VISIBLE);
        } else {
            h.txtBlock.setVisibility(View.GONE);
        }

        h.txtTitle.setText(c.title);
        h.txtDesc.setText(c.description);
        h.txtStatus.setText(c.status);

        // 🖼 IMAGE
        if (c.imageBase64 != null) {
            byte[] bytes = Base64.decode(c.imageBase64, Base64.DEFAULT);
            Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            h.img.setImageBitmap(bmp);
        } else {
            h.img.setImageDrawable(null);
        }

        // 🎨 STATUS COLOR
        if ("Completed".equals(c.status)) {
            h.txtStatus.setTextColor(Color.GREEN);
        } else if ("In Progress".equals(c.status)) {
            h.txtStatus.setTextColor(Color.BLUE);
        } else {
            h.txtStatus.setTextColor(Color.GRAY);
        }

        // 💬 CHAT BUTTON
        h.btnChat.setOnClickListener(v -> {
            Intent i = new Intent(v.getContext(), ChatActivity.class);
            i.putExtra("complaintId", c.id);
            v.getContext().startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView img;
        TextView txtBlock, txtTitle, txtDesc, txtStatus;
        Button btnChat;

        ViewHolder(View v) {
            super(v);
            img = v.findViewById(R.id.img);
            txtBlock = v.findViewById(R.id.txtBlock); // 🔥 WAJIB ADA
            txtTitle = v.findViewById(R.id.txtTitle);
            txtDesc = v.findViewById(R.id.txtDesc);
            txtStatus = v.findViewById(R.id.txtStatus);
            btnChat = v.findViewById(R.id.btnChat);
        }
    }
}



