package com.parkit.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.parkit.R;
import com.parkit.utils.ToastUtil;

public class PublishSpotActivity extends AppCompatActivity {

    private int currentStep = 1;
    private final int totalSteps = 4;
    
    private TextView stepTitleText;
    private LinearProgressIndicator progressBar;
    private FrameLayout stepContainer;
    private Button btnPrev, btnNext;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publish_spot);

        stepTitleText = findViewById(R.id.step_title);
        progressBar = findViewById(R.id.publish_progress);
        stepContainer = findViewById(R.id.step_container);
        btnPrev = findViewById(R.id.prev_button);
        btnNext = findViewById(R.id.next_button);
        btnBack = findViewById(R.id.back_button);

        updateStepUi();

        btnBack.setOnClickListener(v -> finish());
        btnPrev.setOnClickListener(v -> {
            if (currentStep > 1) {
                currentStep--;
                updateStepUi();
            }
        });

        btnNext.setOnClickListener(v -> {
            if (currentStep < totalSteps) {
                if (validateCurrentStep()) {
                    currentStep++;
                    updateStepUi();
                }
            } else {
                handlePublish();
            }
        });
    }

    private void updateStepUi() {
        stepTitleText.setText("Paso " + currentStep + " de " + totalSteps);
        progressBar.setProgress((currentStep * 100) / totalSteps);

        stepContainer.removeAllViews();
        int layoutResId = 0;

        switch (currentStep) {
            case 1: layoutResId = R.layout.step_basic_info; break;
            case 2: layoutResId = R.layout.step_features; break;
            case 3: layoutResId = R.layout.step_images; break;
            case 4: layoutResId = R.layout.step_availability; break;
        }

        if (layoutResId != 0) {
            View stepView = getLayoutInflater().inflate(layoutResId, stepContainer, false);
            stepContainer.addView(stepView);
        }

        btnPrev.setVisibility(currentStep > 1 ? View.VISIBLE : View.GONE);
        btnNext.setText(currentStep == totalSteps ? "Publicar Espacio" : "Continuar");
    }

    private boolean validateCurrentStep() {
        // Validación básica por ahora
        if (currentStep == 1) {
            View v = stepContainer.getChildAt(0);
            EditText title = v.findViewById(R.id.input_title);
            EditText address = v.findViewById(R.id.input_address);
            if (title.getText().toString().trim().isEmpty()) {
                ToastUtil.showWarning(this, "Ingresa un título");
                return false;
            }
            if (address.getText().toString().trim().isEmpty()) {
                ToastUtil.showWarning(this, "Ingresa una dirección");
                return false;
            }
        }
        return true;
    }

    private void handlePublish() {
        ToastUtil.showSuccess(this, "✅ ¡Espacio publicado con éxito!");
        finish();
    }
}
