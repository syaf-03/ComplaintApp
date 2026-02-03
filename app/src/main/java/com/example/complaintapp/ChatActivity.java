package com.example.complaintapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    RecyclerView rvChat;
    EditText etMessage;
    Button btnSend;

    List<ChatMessage> list = new ArrayList<>();
    ChatAdapter adapter;

    String myEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        rvChat = findViewById(R.id.rvChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true); // 🔥 AUTO SCROLL BAWAH
        rvChat.setLayoutManager(lm);

        myEmail = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getEmail();

        adapter = new ChatAdapter(list, myEmail);
        rvChat.setAdapter(adapter);

        String complaintId = getIntent().getStringExtra("complaintId");

        loadMessages(complaintId);

        btnSend.setOnClickListener(v -> sendMessage(complaintId));
    }

    // 📥 LOAD CHAT + NOTIFICATION
    private void loadMessages(String complaintId) {
        FirebaseFirestore.getInstance()
                .collection("complaints")
                .document(complaintId)
                .collection("messages")
                .orderBy("timestamp")
                .addSnapshotListener((snap, e) -> {
                    if (snap == null) return;

                    list.clear();

                    for (var d : snap) {
                        ChatMessage m = d.toObject(ChatMessage.class);
                        list.add(m);

                        // 🔔 LOCAL NOTIFICATION (BUKAN ME)
                        if (m.sender != null && !m.sender.equals(myEmail)) {
                            showNotification(m.text);
                        }
                    }

                    adapter.notifyDataSetChanged();
                    rvChat.scrollToPosition(list.size() - 1);
                });
    }

    // ✉️ SEND MESSAGE
    private void sendMessage(String complaintId) {
        String msg = etMessage.getText().toString().trim();
        if (msg.isEmpty()) return;

        Map<String, Object> data = new HashMap<>();
        data.put("sender", myEmail);
        data.put("text", msg);
        data.put("timestamp", FieldValue.serverTimestamp());

        FirebaseFirestore.getInstance()
                .collection("complaints")
                .document(complaintId)
                .collection("messages")
                .add(data);

        etMessage.setText("");
    }

    // 🔔 LOCAL NOTIFICATION METHOD
    private void showNotification(String message) {

        String channelId = "chat_channel";

        NotificationManager manager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Chat Notification",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(android.R.drawable.ic_dialog_email)
                        .setContentTitle("New Message")
                        .setContentText(message)
                        .setAutoCancel(true);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }
}



