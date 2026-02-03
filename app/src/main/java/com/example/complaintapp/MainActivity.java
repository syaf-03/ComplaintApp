package com.example.complaintapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();

        EditText email = findViewById(R.id.email);
        EditText password = findViewById(R.id.password);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);

        // ================= LOGIN =================
        btnLogin.setOnClickListener(v -> {

            String emailStr = email.getText().toString().trim();
            String passStr = password.getText().toString().trim();

            // ❌ VALIDATION
            if (emailStr.isEmpty() || passStr.isEmpty()) {
                Toast.makeText(this,
                        "Please enter email and password",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            auth.signInWithEmailAndPassword(emailStr, passStr)
                    .addOnSuccessListener(r -> {

                        // 🔔 SIMPAN FCM TOKEN (OPTIONAL)
                        FirebaseMessaging.getInstance().getToken()
                                .addOnSuccessListener(token -> {

                                    String uid = FirebaseAuth.getInstance().getUid();
                                    String userEmail = FirebaseAuth.getInstance()
                                            .getCurrentUser()
                                            .getEmail();

                                    Map<String, Object> data = new HashMap<>();
                                    data.put("email", userEmail);
                                    data.put("fcmToken", token);

                                    FirebaseFirestore.getInstance()
                                            .collection("users")
                                            .document(uid)
                                            .set(data, SetOptions.merge());
                                });

                        startActivity(new Intent(this, DashboardActivity.class));
                        finish();

                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    e.getMessage(),
                                    Toast.LENGTH_SHORT).show()
                    );
        });

        // ================= REGISTER =================
        btnRegister.setOnClickListener(v -> {

            String emailStr = email.getText().toString().trim();
            String passStr = password.getText().toString().trim();

            // ❌ VALIDATION
            if (emailStr.isEmpty() || passStr.isEmpty()) {
                Toast.makeText(this,
                        "Please enter email and password",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (passStr.length() < 6) {
                Toast.makeText(this,
                        "Password must be at least 6 characters",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            auth.createUserWithEmailAndPassword(emailStr, passStr)
                    .addOnSuccessListener(r ->
                            Toast.makeText(this,
                                    "Registered successfully",
                                    Toast.LENGTH_SHORT).show()
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    e.getMessage(),
                                    Toast.LENGTH_SHORT).show()
                    );
        });
    }
}


