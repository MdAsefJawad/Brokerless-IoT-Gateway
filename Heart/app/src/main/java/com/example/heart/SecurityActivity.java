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

public class SecurityActivity extends AppCompatActivity {

    private TextView securityStatusTextView;
    private TextView securityStatusSubText;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status);

        // Initialize UI components
        securityStatusTextView = findViewById(R.id.status_text);
        securityStatusSubText = findViewById(R.id.status_subtext);

        // Reference the Firebase Realtime Database
        databaseReference = FirebaseDatabase.getInstance().getReference().child("random/data");

        // Add ValueEventListener to fetch door_status dynamically
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String latestDoorStatus = null; // Variable to store the latest door status
                    for (DataSnapshot child : snapshot.getChildren()) {
                        // Retrieve "door_status" for each unique node
                        String doorStatus = child.child("door_status").getValue(String.class);
                        if (doorStatus != null) {
                            latestDoorStatus = doorStatus; // Update to the latest available door status
                        }
                    }

                    // Update the UI if a valid door status was found
                    if (latestDoorStatus != null) {
                        updateUI(latestDoorStatus);
                    } else {
                        Log.e("FirebaseData", "No door_status found in any child nodes.");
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
     * Updates the UI based on the door status retrieved from Firebase.
     *
     * @param doorStatus The door status value.
     */
    private void updateUI(String doorStatus) {
        if (doorStatus.contains("Unlocked")) {
            securityStatusTextView.setText("Warning: " + doorStatus);
            securityStatusSubText.setText("Main Door is Unlocked. If you are sure someone you know has unlocked the door/entered the house, please ignore this message. If you are not expecting anyone at this time, it's a caution.");
        } else {
            securityStatusTextView.setText("Secure: " + doorStatus);
            securityStatusSubText.setText("Main Door is locked. There is nothing to worry about.");
        }
    }
}
