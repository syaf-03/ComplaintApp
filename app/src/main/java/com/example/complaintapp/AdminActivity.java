package com.example.complaintapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    List<Complaint> list = new ArrayList<>();
    AdminComplaintAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminComplaintAdapter(list);
        rv.setAdapter(adapter);

        FirebaseFirestore.getInstance()
                .collection("complaints")
                .get()
                .addOnSuccessListener(q -> {
                    list.clear();
                    for (QueryDocumentSnapshot d : q) {
                        Complaint c = d.toObject(Complaint.class);
                        c.id = d.getId();
                        list.add(c);
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
