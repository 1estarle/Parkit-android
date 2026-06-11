package com.parkit.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.parkit.R;
import com.parkit.models.Booking;
import com.parkit.models.ParkingSpot;
import com.parkit.models.User;
import com.parkit.utils.AppDatabase;
import com.parkit.utils.AuthManager;
import com.parkit.utils.ToastUtil;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {

    private ParkingSpot spot;
    private AuthManager authManager;

    private TextView pricePerMinute;
    private TextView pricePerHour;
    private TextView pricePerDay;
    private EditText entryTimeInput;
    private EditText exitTimeInput;
    private TextView durationText;
    private TextView totalPriceText;
    private Button confirmBookingButton;
    private LinearLayout summaryContainer;

    private Calendar entryCalendar;
    private Calendar exitCalendar;
    private SimpleDateFormat dateFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        authManager = new AuthManager(this);
        spot = (ParkingSpot) getIntent().getSerializableExtra("spot");

        if (spot == null) {
            finish();
            return;
        }

        dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        entryCalendar = Calendar.getInstance();
        exitCalendar = Calendar.getInstance();

        // Inicializar vistas
        pricePerMinute = findViewById(R.id.price_per_minute);
        pricePerHour = findViewById(R.id.price_per_hour);
        pricePerDay = findViewById(R.id.price_per_day);
        entryTimeInput = findViewById(R.id.entry_time_input);
        exitTimeInput = findViewById(R.id.exit_time_input);
        durationText = findViewById(R.id.duration_text);
        totalPriceText = findViewById(R.id.total_price_text);
        confirmBookingButton = findViewById(R.id.confirm_booking_button);
        summaryContainer = findViewById(R.id.summary_container);

        // Mostrar precios
        pricePerMinute.setText("$" + spot.getPricePerMinute() + "/min");
        pricePerHour.setText("$" + (spot.getPricePerMinute() * 60) + "/hora");
        pricePerDay.setText("$" + (spot.getPricePerMinute() * 1440) + "/día");

        // Listeners
        entryTimeInput.setOnClickListener(v -> showDateTimePicker(true));
        exitTimeInput.setOnClickListener(v -> {
            if (entryCalendar.getTimeInMillis() == 0) {
                ToastUtil.showWarning(this, getString(R.string.error_invalid_entry_time));
                return;
            }
            showDateTimePicker(false);
        });

        confirmBookingButton.setOnClickListener(v -> handleBooking());

        // Inicial: ocultamos el resumen
        summaryContainer.setVisibility(LinearLayout.GONE);

        findViewById(R.id.back_button).setOnClickListener(v -> finish());
    }

    private void showDateTimePicker(boolean isEntry) {
        Calendar currentCalendar = isEntry ? entryCalendar : exitCalendar;

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    currentCalendar.set(year, month, dayOfMonth);
                    
                    TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                            (timeView, hourOfDay, minute) -> {
                                currentCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                currentCalendar.set(Calendar.MINUTE, minute);
                                currentCalendar.set(Calendar.SECOND, 0);

                                if (isEntry) {
                                    entryTimeInput.setText(dateFormat.format(currentCalendar.getTime()));
                                    exitCalendar.setTimeInMillis(0);
                                    exitTimeInput.setText("");
                                    exitTimeInput.setEnabled(true);
                                } else {
                                    exitTimeInput.setText(dateFormat.format(currentCalendar.getTime()));
                                    updateSummary();
                                }
                            }, currentCalendar.get(Calendar.HOUR_OF_DAY),
                            currentCalendar.get(Calendar.MINUTE), true);

                    timePickerDialog.show();
                },
                currentCalendar.get(Calendar.YEAR),
                currentCalendar.get(Calendar.MONTH),
                currentCalendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.show();
    }

    private void updateSummary() {
        long entryTime = entryCalendar.getTimeInMillis();
        long exitTime = exitCalendar.getTimeInMillis();

        if (entryTime == 0 || exitTime == 0 || exitTime <= entryTime) {
            summaryContainer.setVisibility(LinearLayout.GONE);
            return;
        }

        long durationMillis = exitTime - entryTime;
        int durationMinutes = (int) (durationMillis / (1000 * 60));

        if (durationMinutes <= 0) {
            summaryContainer.setVisibility(LinearLayout.GONE);
            return;
        }

        int totalPrice = durationMinutes * spot.getPricePerMinute();

        // Mostrar duración
        String durationText;
        if (durationMinutes < 60) {
            durationText = durationMinutes + " min";
        } else {
            int hours = durationMinutes / 60;
            int mins = durationMinutes % 60;
            durationText = hours + "h " + (mins > 0 ? mins + "min" : "");
        }

        this.durationText.setText(durationText);
        this.totalPriceText.setText("$" + String.format("%,d", totalPrice).replace(",", "."));

        summaryContainer.setVisibility(LinearLayout.VISIBLE);
    }

    private void handleBooking() {
        if (entryTimeInput.getText().toString().isEmpty()) {
            ToastUtil.showWarning(this, getString(R.string.error_invalid_entry_time));
            return;
        }
        if (exitTimeInput.getText().toString().isEmpty()) {
            ToastUtil.showWarning(this, getString(R.string.error_invalid_exit_time));
            return;
        }

        User user = authManager.getUser();
        if (user == null) {
            ToastUtil.showWarning(this, getString(R.string.booking_login_required));
            return;
        }

        long durationMinutes = (exitCalendar.getTimeInMillis() - entryCalendar.getTimeInMillis()) / (1000 * 60);
        int totalPrice = (int) (durationMinutes * spot.getPricePerMinute());

        // Mostrar Dialog de Pago
        showPaymentDialog(totalPrice);
    }

    private void showPaymentDialog(int amount) {
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_payment, null);
        TextView amountText = dialogView.findViewById(R.id.payment_amount);
        amountText.setText("$" + String.format("%,d", amount).replace(",", "."));

        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        dialogView.findViewById(R.id.pay_webpay).setOnClickListener(v -> {
            dialog.dismiss();
            processPayment(amount);
        });

        dialogView.findViewById(R.id.pay_mercado).setOnClickListener(v -> {
            dialog.dismiss();
            processPayment(amount);
        });

        dialog.show();
    }

    private void processPayment(int amount) {
        ToastUtil.showInfo(this, "Procesando pago...");
        
        // Simular latencia de red
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            saveBookingToDb(amount);
        }, 2000);
    }

    private void saveBookingToDb(int amount) {
        Booking booking = new Booking();
        booking.setSpotId(spot.getId());
        booking.setSpotTitle(spot.getTitle());
        booking.setSpotAddress(spot.getAddress());
        booking.setEntryTime(entryCalendar.getTimeInMillis());
        booking.setExitTime(exitCalendar.getTimeInMillis());
        booking.setTotalPrice(amount);
        booking.setStatus("active");

        new Thread(() -> {
            AppDatabase.getInstance(this).bookingDao().insert(booking);
            runOnUiThread(() -> {
                ToastUtil.showSuccess(this, "✅ Pago exitoso y reserva guardada");
                sendMockNotification(booking);
                finish();
            });
        }).start();
    }

    private void sendMockNotification(Booking booking) {
        // Simulación de notificación push
        android.app.NotificationManager notificationManager = (android.app.NotificationManager) getSystemService(android.content.Context.NOTIFICATION_SERVICE);
        String channelId = "parkit_bookings";
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationChannel channel = new android.app.NotificationChannel(channelId, "Reservas Parkit", android.app.NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }

        androidx.core.app.NotificationCompat.Builder builder = new androidx.core.app.NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("¡Reserva Confirmada!")
                .setContentText("Tu espacio en " + booking.getSpotTitle() + " está listo.")
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
