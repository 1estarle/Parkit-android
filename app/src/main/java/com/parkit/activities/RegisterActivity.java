package com.parkit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.parkit.R;
import com.parkit.models.User;
import com.parkit.utils.AuthManager;
import com.parkit.utils.ToastUtil;

public class RegisterActivity extends AppCompatActivity {

    private EditText nameInput, emailInput, passwordInput, confirmPasswordInput, phoneInput;
    private RadioGroup roleGroup;
    private Button registerButton;
    private TextView loginLink;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        authManager = new AuthManager(this);

        // Inicializar vistas
        nameInput = findViewById(R.id.name_input);
        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        confirmPasswordInput = findViewById(R.id.confirm_password_input);
        phoneInput = findViewById(R.id.phone_input);
        roleGroup = findViewById(R.id.role_group);
        registerButton = findViewById(R.id.register_button);
        loginLink = findViewById(R.id.login_link);

        // Click listeners
        registerButton.setOnClickListener(v -> handleRegister());
        loginLink.setOnClickListener(v -> {
            finish();
        });
    }

    private void handleRegister() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();

        // Validaciones
        if (name.isEmpty()) {
            ToastUtil.showWarning(this, getString(R.string.register_name) + " requerido");
            return;
        }
        if (email.isEmpty()) {
            ToastUtil.showWarning(this, getString(R.string.register_email) + " requerido");
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            ToastUtil.showError(this, getString(R.string.error_invalid_email));
            return;
        }
        if (password.isEmpty() || password.length() < 6) {
            ToastUtil.showError(this, getString(R.string.error_short_password));
            return;
        }
        if (!password.equals(confirmPassword)) {
            ToastUtil.showError(this, getString(R.string.error_password_mismatch));
            return;
        }

        int selectedRoleId = roleGroup.getCheckedRadioButtonId();
        String role = selectedRoleId == R.id.role_landlord ? "arrendador" : "cliente";

        simulateRegister(name, email, role, phone);
    }

    private void simulateRegister(String name, String email, String role, String phone) {
        // Crear usuario simulado
        User user = new User();
        user.setId("user_" + System.currentTimeMillis());
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        user.setPhone(phone);
        user.setAvatar("https://via.placeholder.com/150");
        user.setToken("demo_token_" + System.currentTimeMillis());

        // Guardar sesión
        authManager.saveUser(user);
        authManager.setLoggedIn(true);

        ToastUtil.showSuccess(this, "✅ Cuenta creada exitosamente");

        // Navegar a Home
        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
