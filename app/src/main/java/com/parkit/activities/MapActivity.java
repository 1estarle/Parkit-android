package com.parkit.activities;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager; // Asegúrate de tener esta dependencia

import com.parkit.R;
import com.parkit.models.ParkingSpot;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

public class MapActivity extends AppCompatActivity {

    private static final int REQUEST_PERMISSIONS_REQUEST_CODE = 1;
    private MapView map = null;
    private ParkingSpot spot;
    private MyLocationNewOverlay mLocationOverlay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Configuración de OSMDroid (Identificar la app para evitar bloqueos)
        Context ctx = getApplicationContext();
        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));

        setContentView(R.layout.activity_map);

        // 2. Vincular vista con manejo de nulos
        map = findViewById(R.id.mapview);
        if (map == null) return;

        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);

        // 3. Botón volver
        if (findViewById(R.id.back_button) != null) {
            findViewById(R.id.back_button).setOnClickListener(v -> finish());
        }

        // 4. Configurar Geolocalización y Botones
        setupLocationOverlay();

        if (findViewById(R.id.btn_my_location) != null) {
            findViewById(R.id.btn_my_location).setOnClickListener(v -> {
                if (mLocationOverlay != null && mLocationOverlay.getMyLocation() != null) {
                    map.getController().animateTo(mLocationOverlay.getMyLocation());
                    map.getController().setZoom(17.5);
                } else {
                    Toast.makeText(this, "Obteniendo ubicación...", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (findViewById(R.id.btn_get_directions) != null) {
            findViewById(R.id.btn_get_directions).setOnClickListener(v -> {
                if (spot != null) {
                    // Lógica para abrir Google Maps o una app de navegación externa
                    android.content.Intent intent = new android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("google.navigation:q=" + spot.getLatitude() + "," + spot.getLongitude())
                    );
                    intent.setPackage("com.google.android.apps.maps");
                    if (intent.resolveActivity(getPackageManager()) != null) {
                        startActivity(intent);
                    } else {
                        // Fallback si Google Maps no está instalado
                        android.content.Intent fallback = new android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + spot.getLatitude() + "," + spot.getLongitude())
                        );
                        startActivity(fallback);
                    }
                }
            });
        }

        if (findViewById(R.id.btn_zoom_in) != null) {
            findViewById(R.id.btn_zoom_in).setOnClickListener(v -> map.getController().zoomIn());
        }

        if (findViewById(R.id.btn_zoom_out) != null) {
            findViewById(R.id.btn_zoom_out).setOnClickListener(v -> map.getController().zoomOut());
        }

        // 5. Recibir el objeto de forma segura según la versión de Android
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            spot = getIntent().getSerializableExtra("spot", ParkingSpot.class);
        } else {
            spot = (ParkingSpot) getIntent().getSerializableExtra("spot");
        }

        // 5. Centrar mapa y poner marcador
        if (spot != null) {
            GeoPoint startPoint = new GeoPoint(spot.getLatitude(), spot.getLongitude());
            IMapController mapController = map.getController();
            mapController.setZoom(17.5); // Zoom más preciso
            mapController.setCenter(startPoint);

            Marker startMarker = new Marker(map);
            startMarker.setPosition(startPoint);
            startMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            startMarker.setTitle(spot.getTitle());
            startMarker.setSnippet(spot.getAddress());
            map.getOverlays().add(startMarker);
        }
    }

    private void setupLocationOverlay() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mLocationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), map);
            mLocationOverlay.enableMyLocation();
            // mLocationOverlay.enableFollowLocation(); // Opcional: seguir al usuario al inicio
            map.getOverlays().add(mLocationOverlay);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_PERMISSIONS_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                setupLocationOverlay();
            } else {
                Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (map != null) map.onResume();
        if (mLocationOverlay != null) mLocationOverlay.enableMyLocation();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (map != null) map.onPause();
        if (mLocationOverlay != null) mLocationOverlay.disableMyLocation();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (map != null) {
            map.onDetach(); // Importante para liberar memoria
        }
    }
}