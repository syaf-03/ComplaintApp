package com.example.complaintapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class DashboardActivity extends AppCompatActivity {

    static final int REQ_QR = 200; // 🔥 REQUEST CODE QR

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // ➕ ADD COMPLAINT → SCAN QR FIRST
        findViewById(R.id.btnAdd).setOnClickListener(v -> {
            Intent i = new Intent(this, ScanQrActivity.class);
            startActivityForResult(i, REQ_QR);
        });

        // 📄 VIEW COMPLAINT
        findViewById(R.id.btnView).setOnClickListener(v ->
                startActivity(new Intent(this, ComplaintListActivity.class))
        );

        // 📞 CALL ADMIN
        Button btnCallAdmin = findViewById(R.id.btnCallAdmin);
        btnCallAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:0123456789")); // ADMIN PHONE
            startActivity(intent);
        });

        // 🚪 LOGOUT
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        // 👮 AUTO REDIRECT ADMIN
        String email = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getEmail();

        if (email != null && email.equals("admin@gmail.com")) {
            startActivity(new Intent(this, AdminActivity.class));
            finish();
        }
    }

    // ✅ TERIMA RESULT DARI QR SCAN
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_QR && resultCode == RESULT_OK && data != null) {

            // 🔑 KEY MESTI "block"
            String block = data.getStringExtra("block");

            if (block == null || block.isEmpty()) return;

            // 👉 PASS KE SUBMIT COMPLAINT
            Intent i = new Intent(this, SubmitComplaintActivity.class);
            i.putExtra("block", block);
            startActivity(i);
        }
    }
}



