package com.parkit.activities;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.parkit.R;
import com.parkit.utils.ToastUtil;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        
        Button addSpotButton = findViewById(R.id.add_spot_button);
        if (addSpotButton != null) {
            addSpotButton.setOnClickListener(v -> {
                startActivity(new android.content.Intent(this, PublishSpotActivity.class));
            });
        }

        findViewById(R.id.back_button).setOnClickListener(v -> finish());
    }
}
