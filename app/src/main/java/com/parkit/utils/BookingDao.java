package com.parkit.utils;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.parkit.models.Booking;
import java.util.List;

@Dao
public interface BookingDao {
    @Insert
    void insert(Booking booking);

    @Query("SELECT * FROM bookings ORDER BY entryTime DESC")
    LiveData<List<Booking>> getAllBookings();

    @Query("SELECT * FROM bookings WHERE status = 'active' ORDER BY entryTime ASC")
    LiveData<List<Booking>> getActiveBookings();

    @Query("UPDATE bookings SET status = 'cancelled' WHERE id = :bookingId")
    void cancelBooking(int bookingId);

    @Query("SELECT * FROM bookings WHERE status != 'active' ORDER BY entryTime DESC")
    LiveData<List<Booking>> getPastBookings();
}
