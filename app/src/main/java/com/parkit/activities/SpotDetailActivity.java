package com.parkit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.parkit.R;
import com.parkit.adapters.AmenityAdapter;
import com.parkit.adapters.ReviewAdapter;
import com.parkit.models.ParkingSpot;
import com.parkit.models.Review;
import com.parkit.models.User;
import com.parkit.utils.AuthManager;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class SpotDetailActivity extends AppCompatActivity {

    private ParkingSpot spot;
    private ImageView spotImage;
    private TextView spotTitle, spotAddress, spotPrice, spotDescription;
    private RatingBar ratingBar;
    private TextView reviewCount;
    private RecyclerView amenitiesRecycler, reviewsRecycler;
    private Button bookButton, mapButton;
    private ImageButton editButton;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spot_detail);

        spot = (ParkingSpot) getIntent().getSerializableExtra("spot");
        if (spot == null) { finish(); return; }

        spotImage = findViewById(R.id.spot_image);
        spotTitle = findViewById(R.id.spot_title);
        spotAddress = findViewById(R.id.spot_address);
        spotPrice = findViewById(R.id.spot_price);
        spotDescription = findViewById(R.id.spot_description);
        ratingBar = findViewById(R.id.rating_bar);
        reviewCount = findViewById(R.id.review_count);
        amenitiesRecycler = findViewById(R.id.amenities_recycler);
        reviewsRecycler = findViewById(R.id.reviews_recycler);
        bookButton = findViewById(R.id.book_button);
        mapButton = findViewById(R.id.map_button);
        editButton = findViewById(R.id.edit_button);
        
        authManager = new AuthManager(this);

        if (!spot.getImages().isEmpty()) {
            Glide.with(this).load(spot.getImages().get(0)).placeholder(R.drawable.ic_placeholder).into(spotImage);
        }

        spotTitle.setText(spot.getTitle());
        spotAddress.setText("📍 " + spot.getCommune());
        spotPrice.setText("$" + spot.getPricePerMinute() + "/min");
        spotDescription.setText(spot.getDescription());
        ratingBar.setRating((float) spot.getRating());
        reviewCount.setText(spot.getReviews() + " " + getString(R.string.spot_reviews));

        AmenityAdapter amenityAdapter = new AmenityAdapter(spot.getAmenities());
        amenitiesRecycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        amenitiesRecycler.setAdapter(amenityAdapter);

        setupMockReviews();

        bookButton.setOnClickListener(v -> {
            Intent intent = new Intent(SpotDetailActivity.this, BookingActivity.class);
            intent.putExtra("spot", spot);
            startActivity(intent);
        });

        mapButton.setOnClickListener(v -> {
            Intent intent = new Intent(SpotDetailActivity.this, MapActivity.class);
            intent.putExtra("spot", spot);
            startActivity(intent);
        });

        // Configurar botón editar si el usuario es el dueño (simulado)
        User currentUser = authManager.getUser();
        if (currentUser != null && currentUser.isArrendador()) {
            editButton.setVisibility(View.VISIBLE);
            editButton.setOnClickListener(v -> {
                Intent intent = new Intent(SpotDetailActivity.this, PublishSpotActivity.class);
                intent.putExtra("edit_spot", spot);
                startActivity(intent);
            });
        }

        findViewById(R.id.back_button).setOnClickListener(v -> finish());
    }

    private void setupMockReviews() {
        List<Review> reviews = new ArrayList<>();
        reviews.add(new Review("Camila Silva", "https://i.pravatar.cc/150?u=1", 5, "Excelente ubicación y muy seguro. El dueño fue muy amable.", "Ayer"));
        reviews.add(new Review("Marcos Torres", "https://i.pravatar.cc/150?u=2", 4, "Buen espacio, un poco estrecho pero cumple perfecto.", "Hace 3 días"));
        reviews.add(new Review("Elena Paz", "https://i.pravatar.cc/150?u=3", 5, "Todo impecable. El sistema de entrada es muy moderno.", "Hace 1 semana"));

        ReviewAdapter reviewAdapter = new ReviewAdapter(reviews);
        reviewsRecycler.setLayoutManager(new LinearLayoutManager(this));
        reviewsRecycler.setNestedScrollingEnabled(false);
        reviewsRecycler.setAdapter(reviewAdapter);
    }
}
