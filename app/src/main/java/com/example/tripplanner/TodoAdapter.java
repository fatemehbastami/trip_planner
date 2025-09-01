package com.example.tripplanner;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder> {
    private List<Trip.TodoItem> todoList;
    private String tripId; // For updating Firestore
    private FirebaseFirestore db;

    public TodoAdapter(List<Trip.TodoItem> todoList, String tripId) {
        this.todoList = todoList;
        this.tripId = tripId;
        this.db = FirebaseFirestore.getInstance();
    }

    @Override
    public TodoViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_todo, parent, false);
        return new TodoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(TodoViewHolder holder, int position) {
        Trip.TodoItem todoItem = todoList.get(position);
        holder.checkBox.setText(todoItem.getName());
        holder.checkBox.setChecked(todoItem.isCompleted());
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            todoItem.setCompleted(isChecked);
            // Update Firestore
            if (tripId != null) {
                db.collection("trips").document(tripId)
                        .update("todoList", todoList)
                        .addOnFailureListener(e -> {
                            // Optionally handle error
                            todoItem.setCompleted(!isChecked); // Revert on failure
                            holder.checkBox.setChecked(!isChecked);
                        });
            }
        });
    }

    @Override
    public int getItemCount() {
        return todoList.size();
    }

    public static class TodoViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;

        public TodoViewHolder(View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.todoCheckBox);
        }
    }
}