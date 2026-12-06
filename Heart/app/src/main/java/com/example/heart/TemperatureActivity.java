package com.example.heart;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class TemperatureActivity extends AppCompatActivity {

    private TextView temperatureStatusTextView;
    private TextView temperatureStatusSubText;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status);

        // Initialize UI components
        temperatureStatusTextView = findViewById(R.id.status_text);
        temperatureStatusSubText = findViewById(R.id.status_subtext);

        // Reference the Firebase Realtime Database
        databaseReference = FirebaseDatabase.getInstance().getReference().child("random/data");

        // Add ValueEventListener to fetch temperature dynamically
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    int latestTemperature = -1; // Variable to store the latest temperature
                    for (DataSnapshot child : snapshot.getChildren()) {
                        // Retrieve "temperature" for each unique node
                        Integer temperature = child.child("temperature").getValue(Integer.class);
                        if (temperature != null) {
                            latestTemperature = temperature; // Update to the latest available temperature
                        }
                    }

                    // Update the UI if a valid temperature was found
                    if (latestTemperature != -1) {
                        updateUI(latestTemperature);
                    } else {
                        Log.e("FirebaseData", "No temperature found in any child nodes.");
                    }
                } else {
                    Log.e("FirebaseData", "No data found at /random/data.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseData", "Failed to read data: " + error.getMessage());
            }
        });
    }

    /**
     * Updates the UI based on the temperature retrieved from Firebase.
     *
     * @param temperature The temperature value.
     */
    private void updateUI(int temperature) {
        if (temperature >= 40) {
            temperatureStatusTextView.setText("Critical: High Temperature (" + temperature + "°C)");
            temperatureStatusSubText.setText("Temperature above 40°C indicates that the house temperature is exceptionally high and not suitable for living conditions. Please take necessary action.");
        } else if (temperature <= 5) {
            temperatureStatusTextView.setText("Critical: Low Temperature (" + temperature + "°C)");
            temperatureStatusSubText.setText("Temperature below 5°C indicates that the house temperature is exceptionally low and not suitable for living conditions. Please take necessary action.");
        } else {
            temperatureStatusTextView.setText("Temperature is Normal (" + temperature + "°C)");
            temperatureStatusSubText.setText("Temperature between 5°C and 40°C indicates normal conditions, and there's nothing to worry about.");
        }
    }
}
