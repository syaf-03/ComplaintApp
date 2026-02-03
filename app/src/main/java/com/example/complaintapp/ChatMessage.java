package com.example.complaintapp;

import java.util.Date;

public class ChatMessage {
    public String sender;
    public String text;
    public Date timestamp; // 🔥 GUNA Date (Firestore server time)

    public ChatMessage() {
        // required empty constructor
    }
}

