package com.example.tripplanner;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AddTripActivity extends AppCompatActivity {
    private EditText tripNameEditText, cityEditText, startDateEditText, endDateEditText, peopleEditText, todoEditText;
    private Button addTodoButton, saveTripButton;
    private RecyclerView todoRecyclerView;
    private TodoAdapter todoAdapter;
    private List<Trip.TodoItem> todoList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_trip);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        tripNameEditText = findViewById(R.id.tripNameEditText);
        cityEditText = findViewById(R.id.cityEditText);
        startDateEditText = findViewById(R.id.startDateEditText);
        endDateEditText = findViewById(R.id.endDateEditText);
        peopleEditText = findViewById(R.id.peopleEditText);
        todoEditText = findViewById(R.id.todoEditText);
        addTodoButton = findViewById(R.id.addTodoButton);
        saveTripButton = findViewById(R.id.saveTripButton);
        todoRecyclerView = findViewById(R.id.todoRecyclerView);
        todoList = new ArrayList<>();
        todoAdapter = new TodoAdapter(todoList, null); // tripId is null during creation
        todoRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        todoRecyclerView.setAdapter(todoAdapter);
        calendar = Calendar.getInstance();

        startDateEditText.setOnClickListener(v -> showDatePicker(startDateEditText));
        endDateEditText.setOnClickListener(v -> showDatePicker(endDateEditText));

        addTodoButton.setOnClickListener(v -> {
            String todo = todoEditText.getText().toString().trim();
            if (!todo.isEmpty()) {
                todoList.add(new Trip.TodoItem(todo, false));
                todoAdapter.notifyDataSetChanged();
                todoEditText.setText("");
            }
        });

        saveTripButton.setOnClickListener(v -> saveTrip());
    }

    private void showDatePicker(EditText editText) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                    editText.setText(sdf.format(calendar.getTime()));
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void saveTrip() {
        String tripName = tripNameEditText.getText().toString().trim();
        String city = cityEditText.getText().toString().trim();
        String startDate = startDateEditText.getText().toString().trim();
        String endDate = endDateEditText.getText().toString().trim();
        String people = peopleEditText.getText().toString().trim();

        if (tripName.isEmpty() || city.isEmpty() || startDate.isEmpty() || endDate.isEmpty() || people.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        Map<String, Object> trip = new HashMap<>();
        trip.put("userId", userId);
        trip.put("tripName", tripName);
        trip.put("city", city);
        trip.put("startDate", startDate);
        trip.put("endDate", endDate);
        trip.put("people", people);
        trip.put("todoList", todoList);

        db.collection("trips").add(trip)
                .addOnSuccessListener(documentReference -> {
                    setTripReminder(tripName, startDate);
                    Toast.makeText(AddTripActivity.this, "Trip saved!", Toast.LENGTH_SHORT).show();
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("newTripId", documentReference.getId());
                    setResult(RESULT_OK, resultIntent);
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(AddTripActivity.this, "Failed to save trip.", Toast.LENGTH_SHORT).show());
    }

    private void setTripReminder(String tripName, String startDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Calendar reminderCalendar = Calendar.getInstance();
            reminderCalendar.setTime(sdf.parse(startDate));
            reminderCalendar.add(Calendar.DAY_OF_MONTH, -1); // Set reminder for the night before
            reminderCalendar.set(Calendar.HOUR_OF_DAY, 20); // 8 PM
            reminderCalendar.set(Calendar.MINUTE, 0);
            reminderCalendar.set(Calendar.SECOND, 0);

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            Intent intent = new Intent(this, AlarmReceiver.class);
            intent.putExtra("tripName", tripName);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(this, tripName.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderCalendar.getTimeInMillis(), pendingIntent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}