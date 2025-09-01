package com.example.tripplanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class TripListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private TripAdapter tripAdapter;
    private List<Trip> tripList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private static final int ADD_TRIP_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_list);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        tripList = new ArrayList<>();
        tripAdapter = new TripAdapter(tripList, trip -> {
            Intent intent = new Intent(TripListActivity.this, TripDetailsActivity.class);
            intent.putExtra("trip", trip);
            startActivity(intent);
        });
        recyclerView.setAdapter(tripAdapter);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(TripListActivity.this, AddTripActivity.class);
            startActivityForResult(intent, ADD_TRIP_REQUEST);
        });

        MaterialButton logoutButton = findViewById(R.id.logoutButton);
        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(TripListActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            Toast.makeText(TripListActivity.this, "Logged out", Toast.LENGTH_SHORT).show();
        });

        loadTrips();
    }

    private void loadTrips() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("trips").whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    tripList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Trip trip = document.toObject(Trip.class);
                        trip.setId(document.getId());
                        tripList.add(trip);
                    }
                    tripAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(TripListActivity.this, "Failed to load trips.", Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ADD_TRIP_REQUEST && resultCode == RESULT_OK) {
            loadTrips();
        }
    }
}