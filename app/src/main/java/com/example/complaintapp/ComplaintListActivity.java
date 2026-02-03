package com.example.complaintapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ComplaintListActivity extends AppCompatActivity {

    List<Complaint> list = new ArrayList<>();
    ComplaintAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_list);

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ComplaintAdapter(list);
        rv.setAdapter(adapter);

        loadComplaints();
    }

    private void loadComplaints() {
        String uid = FirebaseAuth.getInstance().getUid();

        FirebaseFirestore.getInstance()
                .collection("complaints")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(q -> {
                    list.clear();
                    for (QueryDocumentSnapshot d : q) {
                        Complaint c = d.toObject(Complaint.class);

                        // 🔥 INI PALING PENTING
                        c.id = d.getId();

                        list.add(c);
                    }
                    adapter.notifyDataSetChanged();
                });
    }

}

