package com.parkit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.parkit.R;
import com.parkit.utils.AuthManager;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Delay de 2 segundos antes de navegar
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            AuthManager authManager = new AuthManager(this);
            
            Intent intent;
            if (authManager.isLoggedIn()) {
                // Usuario ya tiene sesión, ir a Home
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                // No hay sesión, ir a Login
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            
            startActivity(intent);
            finish();
        }, 2000);
    }
}
