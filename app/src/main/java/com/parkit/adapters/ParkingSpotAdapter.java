package com.parkit.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.parkit.R;
import com.parkit.models.ParkingSpot;
import com.bumptech.glide.Glide;

import java.util.List;

public class ParkingSpotAdapter extends RecyclerView.Adapter<ParkingSpotAdapter.ViewHolder> {

    private List<ParkingSpot> spots;
    private OnSpotClickListener listener;

    public interface OnSpotClickListener {
        void onSpotClick(ParkingSpot spot);
    }

    public ParkingSpotAdapter(List<ParkingSpot> spots, OnSpotClickListener listener) {
        this.spots = spots;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_parking_spot, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ParkingSpot spot = spots.get(position);
        holder.bind(spot, listener);
    }

    @Override
    public int getItemCount() {
        return spots.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private ImageView spotImage;
        private TextView spotTitle, spotAddress, spotPrice, spotCommune;
        private RatingBar ratingBar;

        public ViewHolder(@NonNull android.view.View itemView) {
            super(itemView);
            spotImage = itemView.findViewById(R.id.spot_image);
            spotTitle = itemView.findViewById(R.id.spot_title);
            spotAddress = itemView.findViewById(R.id.spot_address);
            spotPrice = itemView.findViewById(R.id.spot_price);
            spotCommune = itemView.findViewById(R.id.spot_commune);
            ratingBar = itemView.findViewById(R.id.spot_rating);
        }

        public void bind(ParkingSpot spot, OnSpotClickListener listener) {
            // Cargar imagen
            if (!spot.getImages().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(spot.getImages().get(0))
                        .placeholder(R.drawable.ic_placeholder)
                        .into(spotImage);
            }

            spotTitle.setText(spot.getTitle());
            spotAddress.setText(spot.getAddress());
            spotPrice.setText("$" + spot.getPricePerMinute() + "/min");
            spotCommune.setText("📍 " + spot.getCommune());
            ratingBar.setRating((float) spot.getRating());

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSpotClick(spot);
                }
            });
        }
    }
}
