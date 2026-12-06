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

public class HumidityActivity extends AppCompatActivity {

    private TextView humidityStatusTextView;
    private TextView humidityStatusSubText;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status);

        // Initialize UI components
        humidityStatusTextView = findViewById(R.id.status_text);
        humidityStatusSubText = findViewById(R.id.status_subtext);

        // Reference the Firebase Realtime Database
        databaseReference = FirebaseDatabase.getInstance().getReference().child("random/data");

        // Add ValueEventListener to fetch humidity dynamically
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    int latestHumidity = -1; // Variable to store the latest humidity value
                    for (DataSnapshot child : snapshot.getChildren()) {
                        // Retrieve "humidity" for each unique node
                        Integer humidity = child.child("humidity").getValue(Integer.class);
                        if (humidity != null) {
                            latestHumidity = humidity; // Update to the latest available humidity value
                        }
                    }

                    // Update the UI if a valid humidity value was found
                    if (latestHumidity != -1) {
                        updateUI(latestHumidity);
                    } else {
                        Log.e("FirebaseData", "No humidity found in any child nodes.");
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
     * Updates the UI based on the humidity retrieved from Firebase.
     *
     * @param humidity The humidity value.
     */
    private void updateUI(int humidity) {
        if (humidity > 90) {
            humidityStatusTextView.setText("Critical: High Humidity (" + humidity + "%)");
            humidityStatusSubText.setText("Humidity above 90% indicates that the air inside the house is not in optimal condition, and people might have problems breathing.");
        } else if (humidity < 20) {
            humidityStatusTextView.setText("Warning: Low Humidity (" + humidity + "%)");
            humidityStatusSubText.setText("Humidity below 20% indicates that the inside of the house is too dry, and people might feel uncomfortable or sweaty.");
        } else {
            humidityStatusTextView.setText("Humidity is Normal (" + humidity + "%)");
            humidityStatusSubText.setText("Humidity between 20% and 90% indicates that the air inside the house is in an optimal condition suitable for relaxation.");
        }
    }
}
