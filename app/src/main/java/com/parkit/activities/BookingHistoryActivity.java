package com.parkit.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.parkit.R;
import com.parkit.models.Booking;
import com.parkit.utils.AppDatabase;
import com.parkit.utils.ToastUtil;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookingHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private View emptyLayout;
    private TabLayout tabLayout;
    private int currentTab = 0; // 0: Active, 1: Past

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_history);

        recyclerView = findViewById(R.id.history_recycler);
        emptyLayout = findViewById(R.id.empty_history_text);
        tabLayout = findViewById(R.id.booking_tabs);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoryAdapter(new ArrayList<>(), this::handleCancel);
        recyclerView.setAdapter(adapter);

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                loadBookings();
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        loadBookings();
    }

    private void loadBookings() {
        if (currentTab == 0) {
            AppDatabase.getInstance(this).bookingDao().getActiveBookings().observe(this, this::updateUi);
        } else {
            AppDatabase.getInstance(this).bookingDao().getPastBookings().observe(this, this::updateUi);
        }
    }

    private void updateUi(List<Booking> bookings) {
        if (bookings == null || bookings.isEmpty()) {
            emptyLayout.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyLayout.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter.setBookings(bookings);
        }
    }

    private void handleCancel(Booking booking) {
        new Thread(() -> {
            AppDatabase.getInstance(this).bookingDao().cancelBooking(booking.getId());
            runOnUiThread(() -> ToastUtil.showSuccess(this, "Reserva cancelada correctamente"));
        }).start();
    }

    private static class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
        private List<Booking> bookings;
        private final OnCancelListener cancelListener;
        private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

        interface OnCancelListener {
            void onCancel(Booking booking);
        }

        public HistoryAdapter(List<Booking> bookings, OnCancelListener cancelListener) {
            this.bookings = bookings;
            this.cancelListener = cancelListener;
        }

        public void setBookings(List<Booking> bookings) {
            this.bookings = bookings;
            notifyDataSetChanged();
        }

        @Override
        public ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            View view = android.view.LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking_history, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Booking booking = bookings.get(position);
            holder.title.setText(booking.getSpotTitle());
            holder.address.setText(booking.getSpotAddress());
            holder.price.setText("$" + String.format("%,d", booking.getTotalPrice()).replace(",", "."));
            
            String dateRange = dateFormat.format(new Date(booking.getEntryTime()));
            holder.date.setText(dateRange);
            
            String status = booking.getStatus();
            holder.status.setText(status.toUpperCase());
            
            if ("active".equals(status)) {
                holder.status.setTextColor(holder.itemView.getContext().getColor(R.color.primary));
                holder.status.setBackgroundTintList(android.content.res.ColorStateList.valueOf(holder.itemView.getContext().getColor(R.color.primary_light)));
                holder.actions.setVisibility(View.VISIBLE);
            } else if ("cancelled".equals(status)) {
                holder.status.setTextColor(holder.itemView.getContext().getColor(R.color.error));
                holder.status.setBackgroundTintList(android.content.res.ColorStateList.valueOf(holder.itemView.getContext().getColor(R.color.bg_light)));
                holder.actions.setVisibility(View.GONE);
            } else {
                holder.status.setTextColor(holder.itemView.getContext().getColor(R.color.text_secondary));
                holder.status.setBackgroundTintList(android.content.res.ColorStateList.valueOf(holder.itemView.getContext().getColor(R.color.divider)));
                holder.actions.setVisibility(View.GONE);
            }

            holder.btnCancel.setOnClickListener(v -> cancelListener.onCancel(booking));
            holder.btnDirections.setOnClickListener(v -> {
                ToastUtil.showInfo(holder.itemView.getContext(), "Abriendo mapa...");
            });
        }

        @Override
        public int getItemCount() {
            return bookings.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView title, address, date, price, status;
            View actions;
            Button btnCancel, btnDirections;

            public ViewHolder(View itemView) {
                super(itemView);
                title = itemView.findViewById(R.id.history_spot_title);
                address = itemView.findViewById(R.id.history_address);
                date = itemView.findViewById(R.id.history_date);
                price = itemView.findViewById(R.id.history_price);
                status = itemView.findViewById(R.id.history_status);
                actions = itemView.findViewById(R.id.actions_container);
                btnCancel = itemView.findViewById(R.id.btn_cancel);
                btnDirections = itemView.findViewById(R.id.btn_directions);
            }
        }
    }
}
