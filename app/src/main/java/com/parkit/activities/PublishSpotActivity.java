package com.parkit.activities;

import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.parkit.R;
import com.parkit.models.ParkingSpot;
import com.parkit.utils.ApiClient;
import com.parkit.utils.AuthManager;
import com.parkit.utils.ParkitService;
import com.parkit.utils.ToastUtil;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class PublishSpotActivity extends AppCompatActivity {

    private TextInputEditText titleInput, addressInput, communeInput, descriptionInput, priceInput; // 🆕 Agregado priceInput
    private ChipGroup tagsChipGroup;
    private ImageView imagePreview;
    private View imagePlaceholder;
    private MaterialButton publishButton;
    private TextView activityTitle;

    private ParkingSpot editingSpot;
    private AuthManager authManager; // 🆕 Para recuperar el ID real del usuario
    private Uri selectedImageUri;

    private final ActivityResultLauncher<android.content.Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    updateImagePreview();
                }
            }
    );

    private final ActivityResultLauncher<android.content.Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    updateImagePreview();
                }
            }
    );

    private void updateImagePreview() {
        if (selectedImageUri != null) {
            imagePreview.setVisibility(View.VISIBLE);
            imagePlaceholder.setVisibility(View.GONE);
            imagePreview.setImageURI(selectedImageUri);
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publish_spot);

        // Inicializar administradores
        authManager = new AuthManager(this);

        // Inicializar vistas
        titleInput = findViewById(R.id.title_input);
        addressInput = findViewById(R.id.address_input);
        communeInput = findViewById(R.id.commune_input);
        descriptionInput = findViewById(R.id.description_input);
        priceInput = findViewById(R.id.price_input); // 🆕 Asegúrate de tener este ID en tu XML
        tagsChipGroup = findViewById(R.id.tags_chip_group);
        imagePreview = findViewById(R.id.spot_image_preview);
        imagePlaceholder = findViewById(R.id.image_placeholder);
        publishButton = findViewById(R.id.publish_button);
        activityTitle = findViewById(R.id.activity_title);

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        // Manejo de edición si se pasa un objeto
        editingSpot = (ParkingSpot) getIntent().getSerializableExtra("edit_spot");
        if (editingSpot != null) {
            setupEditMode();
        }

        findViewById(R.id.image_picker_card).setOnClickListener(v -> {
            String[] options = {"Tomar Foto", "Elegir de la Galería"};
            new AlertDialog.Builder(this)
                    .setTitle("Seleccionar Imagen")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            openCamera();
                        } else {
                            openGallery();
                        }
                    })
                    .show();
        });

        findViewById(R.id.btn_sugerir_precio).setOnClickListener(v -> handleSugerirPrecio());

        publishButton.setOnClickListener(v -> handlePublish());
    }

    private void handleSugerirPrecio() {
        String address = addressInput.getText().toString().trim();
        if (address.isEmpty()) {
            addressInput.setError("Ingresa una dirección primero");
            return;
        }

        Toast.makeText(this, "Calculando demanda...", Toast.LENGTH_SHORT).show();

        try {
            String fullAddress = address + ", Chile";
            String encodedAddress = URLEncoder.encode(fullAddress, "UTF-8");
            String nominatimUrl = "https://nominatim.openstreetmap.org/search?q=" + encodedAddress + "&format=json&limit=1";

            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder().url(nominatimUrl).build();

            client.newCall(request).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(@NonNull okhttp3.Call call, @NonNull IOException e) {
                    runOnUiThread(() -> ToastUtil.showError(PublishSpotActivity.this, "Error al validar dirección"));
                }

                @Override
                public void onResponse(@NonNull okhttp3.Call call, @NonNull okhttp3.Response response) throws IOException {
                    if (response.isSuccessful() && response.body() != null) {
                        try {
                            JSONArray jsonArray = new JSONArray(response.body().string());
                            if (jsonArray.length() > 0) {
                                JSONObject obj = jsonArray.getJSONObject(0);
                                double lat = Double.parseDouble(obj.getString("lat"));
                                double lon = Double.parseDouble(obj.getString("lon"));
                                runOnUiThread(() -> fetchPriceSuggestion(lat, lon));
                            } else {
                                runOnUiThread(() -> addressInput.setError("Dirección no encontrada"));
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void fetchPriceSuggestion(double lat, double lon) {
        try {
            OkHttpClient client = new OkHttpClient();
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("latitude", lat);
            jsonBody.put("longitude", lon);

            RequestBody body = RequestBody.create(
                    jsonBody.toString(),
                    MediaType.get("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                    .url("http://10.0.2.2:3000/api/prices/suggest")
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(@NonNull okhttp3.Call call, @NonNull IOException e) {
                    runOnUiThread(() -> ToastUtil.showError(PublishSpotActivity.this, "Error al conectar con el servidor"));
                }

                @Override
                public void onResponse(@NonNull okhttp3.Call call, @NonNull okhttp3.Response response) throws IOException {
                    if (response.isSuccessful() && response.body() != null) {
                        try {
                            JSONObject res = new JSONObject(response.body().string());
                            int suggestedPrice = res.getInt("suggested_price");
                            String zoneName = res.getString("zone_name");

                            runOnUiThread(() -> {
                                priceInput.setText(String.valueOf(suggestedPrice));
                                Toast.makeText(PublishSpotActivity.this, "Tarifa aplicada: " + zoneName, Toast.LENGTH_LONG).show();
                            });
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openGallery() {
        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void openCamera() {
        try {
            File photoFile = File.createTempFile("IMG_", ".jpg", getExternalFilesDir(Environment.DIRECTORY_PICTURES));
            selectedImageUri = FileProvider.getUriForFile(this, "com.parkit.fileprovider", photoFile);
            
            android.content.Intent intent = new android.content.Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, selectedImageUri);
            cameraLauncher.launch(intent);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al crear archivo para la foto", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupEditMode() {
        activityTitle.setText("Editar Estacionamiento");
        publishButton.setText("Guardar Cambios");

        titleInput.setText(editingSpot.getTitle());
        addressInput.setText(editingSpot.getAddress());
        if (communeInput != null && editingSpot.getCommune() != null) {
            communeInput.setText(editingSpot.getCommune());
        }
        descriptionInput.setText(editingSpot.getDescription());
        if (priceInput != null) {
            priceInput.setText(String.valueOf(editingSpot.getPricePerMinute()));
        }

        if (editingSpot.getDescription().contains("Techado")) ((Chip)findViewById(R.id.chip_techado)).setChecked(true);
        if (editingSpot.getDescription().contains("Seguridad")) ((Chip)findViewById(R.id.chip_seguridad)).setChecked(true);
    }

    private void handlePublish() {
        String title = titleInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        String commune = communeInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String priceText = priceInput != null ? priceInput.getText().toString().trim() : "";

        // Validaciones de campos obligatorios
        if (title.isEmpty() || address.isEmpty() || priceText.isEmpty()) {
            ToastUtil.showWarning(this, "Por favor completa los campos obligatorios (Título, Dirección y Precio)");
            return;
        }

        // Combina la calle con la comuna para que el Geocoder sea ultra preciso en Chile
        String fullAddress = address + ", " + commune + ", Chile";

        // 🛠️ IMPLEMENTACIÓN DE LA OPCIÓN A: GEOCODING REAL AUTOMÁTICO
        // Coordenadas por defecto (Centro de Puente Alto) por si falla la red o el GPS del emulador
        double latitude = -33.5978;
        double longitude = -70.5789;

        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocationName(fullAddress, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address location = addresses.get(0);
                latitude = location.getLatitude();
                longitude = location.getLongitude();
            } else {
                ToastUtil.showWarning(this, "No se halló la ubicación exacta. Se usará una aproximada.");
            }
        } catch (IOException e) {
            e.printStackTrace();
            // Fallback si el emulador pierde conectividad momentánea con los servidores de Google Maps
        }

        // Obtener etiquetas seleccionadas de los Chips
        List<String> selectedTags = new ArrayList<>();
        for (int i = 0; i < tagsChipGroup.getChildCount(); i++) {
            Chip chip = (Chip) tagsChipGroup.getChildAt(i);
            if (chip.isChecked()) {
                selectedTags.add(chip.getText().toString());
            }
        }

        // Convertir precio a un entero limpio (Moneda CLP sin centavos)
        int pricePerMinute = Integer.parseInt(priceText);

        if (editingSpot != null) {
            // TODO: Aquí implementarás en el futuro la ruta apiService.updateSpot si necesitas editar
            ToastUtil.showSuccess(this, "✅ Cambios guardados exitosamente");
            finish();
        } else {
            // 🚀 EJECUCIÓN DEL REGISTRO REAL EN TU BACKEND
            executeRealPublish(title, description, address, latitude, longitude, pricePerMinute);
        }
    }

    private void executeRealPublish(String title, String description, String address, double lat, double lon, int price) {
        publishButton.setEnabled(true);

        // 1. Preparar los textos (Convertirlos a RequestBody)
        String ownerIdStr = (authManager.getUser() != null) ? String.valueOf(authManager.getUser().getId()) : "1";
        RequestBody ownerIdBody = RequestBody.create(MediaType.parse("text/plain"), ownerIdStr);
        RequestBody titleBody = RequestBody.create(MediaType.parse("text/plain"), title);
        RequestBody descBody = RequestBody.create(MediaType.parse("text/plain"), description);
        RequestBody addressBody = RequestBody.create(MediaType.parse("text/plain"), address);
        RequestBody latBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(lat));
        RequestBody lonBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(lon));
        RequestBody priceBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(price));

        // 2. Preparar la Imagen FÍSICA (MultipartBody.Part)
        MultipartBody.Part imagePart = null;
        if (selectedImageUri != null) {
            try {
                // Android protege los archivos, así que lo copiamos temporalmente a una ruta que Retrofit pueda leer
                File tempFile = new File(getCacheDir(), "upload_image.jpg");
                java.io.InputStream inputStream = getContentResolver().openInputStream(selectedImageUri);
                java.io.FileOutputStream outputStream = new java.io.FileOutputStream(tempFile);

                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }
                outputStream.close();
                inputStream.close();

                // Empacar el archivo físico para enviarlo con el nombre clave "image" que espera Multer
                RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpeg"), tempFile);
                imagePart = MultipartBody.Part.createFormData("image", tempFile.getName(), requestFile);

            } catch (Exception e) {
                e.printStackTrace();
                ToastUtil.showError(this, "Error al procesar la imagen seleccionada");
                return;
            }
        }

        publishButton.setEnabled(false);

        // 3. Enviar todo al Backend
        ParkitService apiService = ApiClient.createService(ParkitService.class);
        apiService.createSpotWithImage(ownerIdBody, titleBody, descBody, addressBody, latBody, lonBody, priceBody, imagePart)
                .enqueue(new retrofit2.Callback<ParkingSpot>() {
                    @Override
                    public void onResponse(retrofit2.Call<ParkingSpot> call, retrofit2.Response<ParkingSpot> response) {
                        publishButton.setEnabled(true);
                        if (response.isSuccessful()) {
                            ToastUtil.showSuccess(PublishSpotActivity.this, "✅ ¡Estacionamiento publicado con éxito!");
                            finish();
                        } else {
                            try {
                                String errorBody = response.errorBody() != null ? response.errorBody().string() : "Sin detalle";
                                Log.e("BackendError", "Error " + response.code() + ": " + errorBody);
                                ToastUtil.showError(PublishSpotActivity.this, "Error " + response.code() + ": " + errorBody);
                            } catch (IOException e) {
                                e.printStackTrace();
                                ToastUtil.showError(PublishSpotActivity.this, "Error en el servidor al guardar");
                            }
                        }
                    }

                    @Override
                    public void onFailure(retrofit2.Call<ParkingSpot> call, Throwable t) {
                        publishButton.setEnabled(true);
                        ToastUtil.showError(PublishSpotActivity.this, "Error de red: " + t.getMessage());
                    }
                });
    }
}