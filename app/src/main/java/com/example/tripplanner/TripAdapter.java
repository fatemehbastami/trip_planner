package com.example.tripplanner;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {
    private List<Trip> tripList;
    private OnTripClickListener listener;
    private FirebaseFirestore db;
    private Context context;

    public interface OnTripClickListener {
        void onTripClick(Trip trip);
    }

    public TripAdapter(List<Trip> tripList, OnTripClickListener listener) {
        this.tripList = tripList;
        this.listener = listener;
        this.db = FirebaseFirestore.getInstance();
    }

    @Override
    public TripViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(TripViewHolder holder, int position) {
        Trip trip = tripList.get(position);
        holder.tripNameTextView.setText(trip.getTripName());
        holder.cityTextView.setText(trip.getCity());
        holder.itemView.setOnClickListener(v -> listener.onTripClick(trip));
        holder.deleteButton.setOnClickListener(v -> {
            // Delete from Firestore
            db.collection("trips").document(trip.getId())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        // Remove from local list and update UI
                        int index = tripList.indexOf(trip);
                        tripList.remove(index);
                        notifyItemRemoved(index);
                        // Cancel the trip's reminder
                        cancelTripReminder(trip.getTripName());
                    })
                    .addOnFailureListener(e -> {
                        // Handle error
                    });
        });
    }

    @Override
    public int getItemCount() {
        return tripList.size();
    }

    private void cancelTripReminder(String tripName) {
        try {
            android.app.AlarmManager alarmManager = (android.app.AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            Intent intent = new Intent(context, AlarmReceiver.class);
            android.app.PendingIntent pendingIntent = android.app.PendingIntent.getBroadcast(
                    context, tripName.hashCode(), intent,
                    android.app.PendingIntent.FLAG_NO_CREATE | android.app.PendingIntent.FLAG_IMMUTABLE
            );
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent);
                pendingIntent.cancel();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class TripViewHolder extends RecyclerView.ViewHolder {
        TextView tripNameTextView, cityTextView;
        ImageButton deleteButton;

        public TripViewHolder(View itemView) {
            super(itemView);
            tripNameTextView = itemView.findViewById(R.id.tripNameTextView);
            cityTextView = itemView.findViewById(R.id.cityTextView);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}