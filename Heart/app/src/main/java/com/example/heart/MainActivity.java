package com.example.heart;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button monitorButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        monitorButton = findViewById(R.id.monitor_button);

        monitorButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Second_Activity.class);
            startActivity(intent);
        });
    }
}
