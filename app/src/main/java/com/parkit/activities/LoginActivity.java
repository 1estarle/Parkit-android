package com.parkit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.parkit.R;
import com.parkit.models.User;
import com.parkit.utils.ApiClient;
import com.parkit.utils.AuthManager;
import com.parkit.utils.ParkitService;
import com.parkit.utils.ToastUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private Button loginButton;
    private TextView signupLink;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authManager = new AuthManager(this);

        // Inicializar vistas
        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        loginButton = findViewById(R.id.login_button);
        signupLink = findViewById(R.id.signup_link);

        // Click listeners
        loginButton.setOnClickListener(v -> handleLogin());
        signupLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void handleLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            ToastUtil.showWarning(this, "Completa todos los campos");
            return;
        }

        User loginRequest = new User();
        loginRequest.setEmail(email);
        // En una app real no enviamos el password así, pero para la demo:
        loginRequest.setToken(password); 

        ParkitService service = ApiClient.createService(ParkitService.class);
        service.login(loginRequest).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    authManager.saveUser(user);
                    authManager.setLoggedIn(true);
                    
                    ToastUtil.showSuccess(LoginActivity.this, "✅ Bienvenido, " + user.getName());
                    
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    ToastUtil.showError(LoginActivity.this, "Credenciales incorrectas");
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                // Fallback para demo offline
                if (email.equals("cliente@test.com") || email.equals("arrendador@test.com")) {
                    simulateLogin(email.split("@")[0], email, email.contains("arrendador") ? "arrendador" : "cliente");
                } else {
                    ToastUtil.showError(LoginActivity.this, "Error de conexión con el servidor");
                }
            }
        });
    }

    private void simulateLogin(String name, String email, String role) {
        // Crear usuario
        User user = new User();
        user.setId("user_" + System.currentTimeMillis());
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        user.setAvatar("https://ui-avatars.com/api/?name=" + name.replace(" ", "+") + "&background=8B5CF6&color=fff");
        user.setToken("demo_token_" + System.currentTimeMillis());

        // Guardar sesión
        authManager.saveUser(user);
        authManager.setLoggedIn(true);

        ToastUtil.showSuccess(this, "✅ Bienvenido, " + name);

        // Navegar a Home
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
