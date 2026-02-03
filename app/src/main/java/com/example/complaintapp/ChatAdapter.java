package com.example.complaintapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int LEFT = 0;
    private static final int RIGHT = 1;

    List<ChatMessage> list;
    String currentEmail;

    public ChatAdapter(List<ChatMessage> list, String currentEmail) {
        this.list = list;
        this.currentEmail = currentEmail;
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage m = list.get(position);
        if (m.sender != null && m.sender.equals(currentEmail)) {
            return RIGHT;
        }
        return LEFT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        if (viewType == RIGHT) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_chat_right, parent, false);
            return new RightVH(v);
        } else {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_chat_left, parent, false);
            return new LeftVH(v);
        }
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecyclerView.ViewHolder holder, int position) {

        ChatMessage m = list.get(position);

        if (holder instanceof RightVH) {
            ((RightVH) holder).txtMsg.setText(m.text);
        } else {
            ((LeftVH) holder).txtMsg.setText(m.text);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class LeftVH extends RecyclerView.ViewHolder {
        TextView txtMsg;
        LeftVH(View v) {
            super(v);
            txtMsg = v.findViewById(R.id.txtMsg);
        }
    }

    static class RightVH extends RecyclerView.ViewHolder {
        TextView txtMsg;
        RightVH(View v) {
            super(v);
            txtMsg = v.findViewById(R.id.txtMsg);
        }
    }
}




