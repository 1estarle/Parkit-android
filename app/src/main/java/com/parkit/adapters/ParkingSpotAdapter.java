package com.parkit.adapters;

import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.parkit.R;
import com.parkit.models.ParkingSpot;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;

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
            // Obtener la ruta de la imagen que mapeamos con @SerializedName("image_url")
            String rawUrl = spot.getImageUrl();

            if (rawUrl != null && !rawUrl.isEmpty() && !rawUrl.equalsIgnoreCase("null")) {
                // Construir la URL completa apuntando a tu servidor local
                String fullImageUrl = "http://10.0.2.2:3000" + rawUrl;

                // Forzar a Glide a descargar la foto real con listener de errores
                Glide.with(itemView.getContext())
                        .load(fullImageUrl)
                        .listener(new RequestListener<Drawable>() {
                            @Override
                            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                Log.e("GlideError", "Fallo al cargar la imagen. URL: " + fullImageUrl, e);
                                return false; 
                            }

                            @Override
                            public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                Log.d("GlideSuccess", "¡Imagen cargada con éxito!: " + fullImageUrl);
                                return false;
                            }
                        })
                        .placeholder(R.drawable.ic_placeholder)
                        .error(R.drawable.ic_placeholder) // Por si falla la descarga
                        .into(spotImage);
            } else {
                // Si no tiene foto, dejamos el marcador por defecto
                spotImage.setImageResource(R.drawable.ic_placeholder);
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
