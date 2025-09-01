package com.example.tripplanner;

import android.app.Application;
import com.google.firebase.FirebaseApp;

public class TripPlannerApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
    }
}