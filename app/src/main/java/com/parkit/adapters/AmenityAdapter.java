package com.parkit.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.parkit.R;

import java.util.List;

public class AmenityAdapter extends RecyclerView.Adapter<AmenityAdapter.ViewHolder> {

    private List<String> amenities;

    public AmenityAdapter(List<String> amenities) {
        this.amenities = amenities;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_amenity, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(amenities.get(position));
    }

    @Override
    public int getItemCount() {
        return amenities.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView amenityText;

        public ViewHolder(@NonNull android.view.View itemView) {
            super(itemView);
            amenityText = itemView.findViewById(R.id.amenity_text);
        }

        public void bind(String amenity) {
            amenityText.setText(amenity);
        }
    }
}
