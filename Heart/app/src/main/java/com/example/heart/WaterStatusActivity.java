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

public class WaterStatusActivity extends AppCompatActivity {

    private TextView waterStatusTextView;
    private TextView waterStatusSubText;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status);

        // Initialize UI components
        waterStatusTextView = findViewById(R.id.status_text);
        waterStatusSubText = findViewById(R.id.status_subtext);

        // Reference the Firebase Realtime Database
        databaseReference = FirebaseDatabase.getInstance().getReference().child("random/data");

        // Add ValueEventListener to fetch water_level dynamically
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    int latestWaterLevel = -1; // Initialize variable for latest water level
                    for (DataSnapshot child : snapshot.getChildren()) {
                        // Retrieve "water_level" for each unique node
                        Integer waterLevel = child.child("water_level").getValue(Integer.class);
                        if (waterLevel != null) {
                            latestWaterLevel = waterLevel; // Update to the latest available value
                        }
                    }

                    // Update the UI if a valid water level was found
                    if (latestWaterLevel != -1) {
                        updateUI(latestWaterLevel);
                    } else {
                        Log.e("FirebaseData", "No water_level found in any child nodes.");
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

    private void updateUI(int waterLevel) {
        if (waterLevel > 90) {
            waterStatusTextView.setText("Critical: Water Level is " + waterLevel + "%");
            waterStatusSubText.setText("The water level above 90% indicates that the vertically placed water sensor is more than 90% submerged in water from the ground level. Immediate actions are needed.");
        } else if (waterLevel < 15) {
            waterStatusTextView.setText("Warning: Water Level is below " + waterLevel + "%");
            waterStatusSubText.setText("The water level below 15% indicates that the vertically placed water sensor is less than 15% submerged in water from the ground level. The condition is optimal, and there's nothing to worry about.");
        } else if (waterLevel >= 50 && waterLevel <= 70) {
            waterStatusTextView.setText("Water Level is Increasing (" + waterLevel + "%)");
            waterStatusSubText.setText("The water level between 50% and 70% indicates that the vertically placed water sensor is more than half submerged in water. There's possibly a leak/overflow causing the increase. Immediate action is needed.");
        } else {
            waterStatusTextView.setText("Water Level: " + waterLevel + "%");
            waterStatusSubText.setText("The water level between 15% and 50% indicates that the vertically placed water sensor is gradually getting submerged in water from the ground level. Keep monitoring.");
        }
    }
}
