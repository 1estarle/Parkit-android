package com.parkit.utils;

import com.parkit.models.Booking;
import com.parkit.models.ParkingSpot;
import com.parkit.models.User;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ParkitService {
    @GET("spots")
    Call<List<ParkingSpot>> getParkingSpots();

    @POST("auth/login")
    Call<User> login(@Body User loginRequest);

    @POST("spots")
    Call<ParkingSpot> createSpot(@Body ParkingSpot spot);

    @POST("bookings")
    Call<Booking> createBooking(@Body Booking booking);
}
