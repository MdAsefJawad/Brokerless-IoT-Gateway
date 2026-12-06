package com.example.heart;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class Second_Activity extends AppCompatActivity {

    private Button checkWaterStatusButton, checkSecurityButton, checkTemperatureButton, checkHumidityButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        checkWaterStatusButton = findViewById(R.id.check_water_status_button);
        checkSecurityButton = findViewById(R.id.check_security_button);
        checkTemperatureButton = findViewById(R.id.check_temperature_button);
        checkHumidityButton = findViewById(R.id.check_humidity_button);

        checkWaterStatusButton.setOnClickListener(v -> {
            Intent intent = new Intent(Second_Activity.this, WaterStatusActivity.class);
            startActivity(intent);
        });

        checkSecurityButton.setOnClickListener(v -> {
            Intent intent = new Intent(Second_Activity.this, SecurityActivity.class);
            startActivity(intent);
        });

        checkTemperatureButton.setOnClickListener(v -> {
            Intent intent = new Intent(Second_Activity.this, TemperatureActivity.class);
            startActivity(intent);
        });

        checkHumidityButton.setOnClickListener(v -> {
            Intent intent = new Intent(Second_Activity.this, HumidityActivity.class);
            startActivity(intent);
        });
    }
}
