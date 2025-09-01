package com.example.tripplanner;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class TripDetailsActivity extends AppCompatActivity {
    private TextView tripNameTextView, cityTextView, startDateTextView, endDateTextView, peopleTextView;
    private RecyclerView todoRecyclerView;
    private TodoAdapter todoAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_details);

        tripNameTextView = findViewById(R.id.tripNameTextView);
        cityTextView = findViewById(R.id.cityTextView);
        startDateTextView = findViewById(R.id.startDateTextView);
        endDateTextView = findViewById(R.id.endDateTextView);
        peopleTextView = findViewById(R.id.peopleTextView);
        todoRecyclerView = findViewById(R.id.todoRecyclerView);

        Trip trip = (Trip) getIntent().getSerializableExtra("trip");
        if (trip != null) {
            tripNameTextView.setText(trip.getTripName());
            cityTextView.setText(trip.getCity());
            startDateTextView.setText(trip.getStartDate());
            endDateTextView.setText(trip.getEndDate());
            peopleTextView.setText(trip.getPeople());

            todoAdapter = new TodoAdapter(trip.getTodoList(), trip.getId());
            todoRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            todoRecyclerView.setAdapter(todoAdapter);
        }
    }
}