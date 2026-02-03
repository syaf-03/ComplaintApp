package com.example.complaintapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

public class SubmitComplaintActivity extends AppCompatActivity {

    static final int REQ_CAMERA = 100;
    static final int REQ_GALLERY = 101;

    ImageView imgPreview;
    Bitmap bitmap;
    Uri imageUri;

    EditText etBlock; // 🔥 QR BLOCK

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_complaint);

        imgPreview = findViewById(R.id.imgPreview);

        Button btnCamera = findViewById(R.id.btnCamera);
        Button btnPick = findViewById(R.id.btnPickImage);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        EditText etTitle = findViewById(R.id.etTitle);
        EditText etDesc = findViewById(R.id.etDesc);
        etBlock = findViewById(R.id.etBlock); // 🔥

        // ✅ TERIMA DATA QR
        String blockName = getIntent().getStringExtra("block");

        if (blockName == null || blockName.isEmpty()) {
            Toast.makeText(this,
                    "Please scan QR before submitting complaint",
                    Toast.LENGTH_LONG).show();
            finish(); // ❌ TAK BOLEH MASUK TANPA QR
            return;
        }

        etBlock.setText(blockName);
        etBlock.setEnabled(false); // 🔒 LOCK

        // 📷 CAMERA
        btnCamera.setOnClickListener(v -> {
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(i, REQ_CAMERA);
        });

        // 🖼️ GALLERY
        btnPick.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, REQ_GALLERY);
        });

        // 🚀 SUBMIT
        btnSubmit.setOnClickListener(v -> {

            String title = etTitle.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();

            // ❌ VALIDATION
            if (title.isEmpty()) {
                etTitle.setError("Title required");
                etTitle.requestFocus();
                return;
            }

            if (desc.isEmpty()) {
                etDesc.setError("Description required");
                etDesc.requestFocus();
                return;
            }

            String base64Image = null;

            if (bitmap != null) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 50, baos);
                base64Image = Base64.encodeToString(
                        baos.toByteArray(), Base64.DEFAULT);
            }

            Map<String, Object> complaint = new HashMap<>();
            complaint.put("title", title);
            complaint.put("description", desc);
            complaint.put("imageBase64", base64Image);
            complaint.put("block", blockName); // 🔥 SIMPAN BLOCK
            complaint.put("status", "Pending");
            complaint.put("userId", FirebaseAuth.getInstance().getUid());
            complaint.put("timestamp", System.currentTimeMillis());

            FirebaseFirestore.getInstance()
                    .collection("complaints")
                    .add(complaint)
                    .addOnSuccessListener(doc -> {
                        Toast.makeText(this,
                                "Complaint Submitted", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });
    }

    // 📥 CAMERA & GALLERY RESULT
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        try {
            if (resultCode != RESULT_OK || data == null) return;

            if (requestCode == REQ_CAMERA && data.getExtras() != null) {
                bitmap = (Bitmap) data.getExtras().get("data");
                imgPreview.setImageBitmap(bitmap);
            }

            if (requestCode == REQ_GALLERY) {
                imageUri = data.getData();
                bitmap = MediaStore.Images.Media.getBitmap(
                        getContentResolver(), imageUri);
                imgPreview.setImageBitmap(bitmap);
            }

        } catch (Exception e) {
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}


