package com.parkit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.parkit.R;
import com.parkit.models.User;
import com.parkit.utils.ApiClient;       // Importamos tu ApiClient
import com.parkit.utils.ParkitService;   // Enlazado correctamente con tu interfaz
import com.parkit.utils.AuthManager;
import com.parkit.utils.ToastUtil;

import retrofit2.Call;                    // Importación necesaria para Retrofit
import retrofit2.Callback;                // Importación necesaria para Retrofit
import retrofit2.Response;                // Importación necesaria para Retrofit

public class RegisterActivity extends AppCompatActivity {

    private EditText nameInput, emailInput, passwordInput, confirmPasswordInput, phoneInput;
    private MaterialButtonToggleGroup roleToggleGroup;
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
        roleToggleGroup = findViewById(R.id.role_toggle_group);
        registerButton = findViewById(R.id.register_button);
        loginLink = findViewById(R.id.login_link);

        ImageButton backButton = findViewById(R.id.back_button);
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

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

        int selectedRoleId = roleToggleGroup.getCheckedButtonId();
        String role = selectedRoleId == R.id.role_landlord ? "arrendador" : "cliente";

        // Cambiamos el método simulado por la llamada real de red
        executeRealRegister(name, email, password, role, phone);
    }

    // 🛠️ FUNCIÓN CONECTADA A TU BASE DE DATOS MEDIANTE PARKITSERVICE
    private void executeRealRegister(String name, String email, String password, String role, String phone) {
        // 1. Instanciar el servicio de red usando el ApiClient y ParkitService
        ParkitService apiService = ApiClient.createService(ParkitService.class);

        // 2. Empacar los datos en el objeto que viajará hacia el Backend en Node.js
        User registerRequest = new User();
        registerRequest.setName(name);
        registerRequest.setEmail(email);
        registerRequest.setPassword(password); // Viaja de forma segura en el cuerpo de la petición
        registerRequest.setRole(role);
        registerRequest.setPhone(phone.isEmpty() ? null : phone);

        // Bloquear el botón momentáneamente para evitar múltiples registros accidentales
        registerButton.setEnabled(false);

        // 3. Disparar la petición asíncrona hacia Node.js + PostgreSQL
        apiService.register(registerRequest).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                // Habilitar el botón nuevamente al recibir respuesta del servidor
                registerButton.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    // Servidor guardó el registro con éxito y nos devuelve el usuario estructurado con su ID real
                    User createdUser = response.body();

                    // Guardar la sesión activa de forma local
                    authManager.saveUser(createdUser);
                    authManager.setLoggedIn(true);

                    ToastUtil.showSuccess(RegisterActivity.this, "✅ Cuenta creada exitosamente en base de datos");

                    // Redireccionar al Home (MainActivity)
                    Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    // Errores controlados devueltos por el backend (ej: correo ya en uso)
                    ToastUtil.showError(RegisterActivity.this, "Fallo al registrar: El correo ya se encuentra en uso");
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                // Error físico de infraestructura de red (servidor local apagado o desconectado)
                registerButton.setEnabled(true);
                ToastUtil.showError(RegisterActivity.this, "Error de red: Conexión rechazada por el servidor");
            }
        });
    }
}