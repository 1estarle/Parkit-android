package com.parkit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.parkit.R;
import com.parkit.adapters.ParkingSpotAdapter;
import com.parkit.models.ParkingSpot;
import com.parkit.models.User;
import com.parkit.utils.ApiClient;
import com.parkit.utils.AuthManager;
import com.parkit.utils.MockData;
import com.parkit.utils.ParkitService;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView spotsRecyclerView;
    private ParkingSpotAdapter adapter;
    private List<ParkingSpot> allSpots = new ArrayList<>();
    private List<ParkingSpot> filteredSpots = new ArrayList<>();
    private ChipGroup filterChips;
    private EditText searchInput;
    private TextView userGreeting;
    private ImageButton profileButton;
    private ExtendedFloatingActionButton fabPublish;
    private AuthManager authManager;
    private String selectedCommune = "Todas";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        authManager = new AuthManager(this);

        spotsRecyclerView = findViewById(R.id.spots_recycler);
        filterChips = findViewById(R.id.filter_chips);
        searchInput = findViewById(R.id.search_input);
        userGreeting = findViewById(R.id.user_greeting);
        profileButton = findViewById(R.id.profile_button);
        fabPublish = findViewById(R.id.fab_publish);

        adapter = new ParkingSpotAdapter(filteredSpots, spot -> {
            Intent intent = new Intent(MainActivity.this, SpotDetailActivity.class);
            intent.putExtra("spot", spot);
            startActivity(intent);
        });

        spotsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        spotsRecyclerView.setAdapter(adapter);

        User currentUser = authManager.getUser();
        if (currentUser != null) {
            String firstName = currentUser.getName().split(" ")[0];
            userGreeting.setText("Hola, " + firstName + " 👋");

            // Mostrar botón de publicar según el "Modo Arrendador" (Interfaz Dual)
            boolean isLandlordMode = authManager.isArrendadorModeActive();
            if (isLandlordMode) {
                fabPublish.setVisibility(android.view.View.VISIBLE);
                fabPublish.setOnClickListener(v -> {
                    startActivity(new Intent(MainActivity.this, PublishSpotActivity.class));
                });
            } else {
                fabPublish.setVisibility(android.view.View.GONE);
            }
        }

        profileButton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        });

        // Aplicar visibilidad inicial
        updateFabVisibility();

        searchInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterBySearch(s.toString().trim());
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Sincronizar visibilidad cada vez que volvemos a la pantalla
        updateFabVisibility();
        // Refrescar la lista de estacionamientos automáticamente
        fetchSpotsFromServer();
    }

    private void updateFabVisibility() {
        if (fabPublish != null) {
            boolean isLandlordMode = authManager.isArrendadorModeActive();
            fabPublish.setVisibility(isLandlordMode ? android.view.View.VISIBLE : android.view.View.GONE);
            if (isLandlordMode) {
                fabPublish.setOnClickListener(v -> {
                    startActivity(new Intent(MainActivity.this, PublishSpotActivity.class));
                });
            }
        }
    }

    private void fetchSpotsFromServer() {
        ParkitService service = ApiClient.createService(ParkitService.class);
        service.getParkingSpots().enqueue(new Callback<List<ParkingSpot>>() {
            @Override
            public void onResponse(Call<List<ParkingSpot>> call, Response<List<ParkingSpot>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allSpots = response.body();
                    updateList(allSpots);
                    setupFilters();
                }
            }
            @Override
            public void onFailure(Call<List<ParkingSpot>> call, Throwable t) {
                // Fallback a datos mock si falla
                allSpots = MockData.getParkingSpots();
                updateList(allSpots);
                setupFilters();
            }
        });
    }

    private void updateList(List<ParkingSpot> newList) {
        filteredSpots.clear();
        filteredSpots.addAll(newList);
        adapter.notifyDataSetChanged();
    }

    private void setupFilters() {
        filterChips.removeAllViews();
        Set<String> communes = new HashSet<>();
        communes.add("Todas");
        for (ParkingSpot spot : allSpots) {
            communes.add(spot.getCommune());
        }

        for (String commune : communes) {
            Chip chip = new Chip(this);
            chip.setText(commune);
            chip.setCheckable(true);
            if ("Todas".equals(commune)) chip.setChecked(true);
            
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedCommune = commune;
                    filterByCommune(commune);
                }
            });
            filterChips.addView(chip);
        }
    }

    private void filterByCommune(String commune) {
        filteredSpots.clear();
        if ("Todas".equals(commune)) {
            filteredSpots.addAll(allSpots);
        } else {
            for (ParkingSpot spot : allSpots) {
                if (spot.getCommune().equals(commune)) filteredSpots.add(spot);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void filterBySearch(String query) {
        filteredSpots.clear();
        for (ParkingSpot spot : allSpots) {
            if (spot.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                spot.getAddress().toLowerCase().contains(query.toLowerCase())) {
                filteredSpots.add(spot);
            }
        }
        adapter.notifyDataSetChanged();
    }
}
