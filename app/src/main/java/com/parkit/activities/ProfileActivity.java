package com.parkit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.parkit.R;
import com.parkit.models.User;
import com.parkit.utils.AuthManager;
import com.parkit.utils.ToastUtil;
import com.bumptech.glide.Glide;

public class ProfileActivity extends AppCompatActivity {

    private AuthManager authManager;
    private User user;
    private ImageView avatarImage;
    private TextView nameText, emailText, roleText, phoneText;
    private Button logoutButton;
    private SwitchMaterial switchLandlordMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        authManager = new AuthManager(this);
        user = authManager.getUser();

        // Inicializar vistas
        avatarImage = findViewById(R.id.avatar_image);
        nameText = findViewById(R.id.name_text);
        emailText = findViewById(R.id.email_text);
        roleText = findViewById(R.id.role_text);
        phoneText = findViewById(R.id.phone_text);
        logoutButton = findViewById(R.id.logout_button);
        switchLandlordMode = findViewById(R.id.switch_landlord_mode);
        Button historyButton = findViewById(R.id.history_button);
        ImageButton backButton = findViewById(R.id.back_button);

        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        // Configurar Switch según estado guardado
        boolean isLandlordMode = authManager.isArrendadorModeActive();
        if (switchLandlordMode != null) {
            switchLandlordMode.setChecked(isLandlordMode);
            switchLandlordMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
                authManager.setArrendadorModeActive(isChecked);
                ToastUtil.showInfo(this, isChecked ? "Modo Arrendador activado" : "Modo Cliente activado");
            });
        }

        if (user != null) {
            // Cargar avatar
            Glide.with(this)
                    .load(user.getAvatar())
                    .placeholder(R.drawable.ic_placeholder)
                    .circleCrop()
                    .into(avatarImage);

            // Llenar datos
            nameText.setText(user.getName());
            emailText.setText(user.getEmail());
            roleText.setText(user.isArrendador() ? "ARRENDADOR" : "CLIENTE");
            phoneText.setText(user.getPhone() != null ? user.getPhone() : "No registrado");

            // Listener historial
            historyButton.setOnClickListener(v -> {
                startActivity(new Intent(ProfileActivity.this, BookingHistoryActivity.class));
            });

            // Si es arrendador, mostrar opción de dashboard
            if (user.isArrendador()) {
                Button dashboardButton = findViewById(R.id.dashboard_button);
                if (dashboardButton != null) {
                    dashboardButton.setVisibility(View.VISIBLE);
                    dashboardButton.setOnClickListener(v -> {
                        startActivity(new Intent(ProfileActivity.this, DashboardActivity.class));
                    });
                }
            }
        }

        // Listeners
        logoutButton.setOnClickListener(v -> handleLogout());
    }

    private void handleLogout() {
        authManager.logout();
        ToastUtil.showInfo(this, "Sesión cerrada. ¡Hasta pronto! 👋");

        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
