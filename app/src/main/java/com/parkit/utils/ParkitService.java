package com.parkit.utils;

import com.parkit.models.Booking;
import com.parkit.models.ParkingSpot;
import com.parkit.models.User;
import java.util.List;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;



public interface ParkitService {
    @GET("spots")
    Call<List<ParkingSpot>> getParkingSpots();

    @POST("auth/login")
    Call<User> login(@Body User loginRequest);

    @POST("auth/register")
    Call<User> register(@Body User registerRequest);

    @Multipart
    @POST("api/spots")
    Call<ParkingSpot> createSpotWithImage(
            @Part("ownerId") RequestBody ownerId,
            @Part("title") RequestBody title,
            @Part("description") RequestBody description,
            @Part("address") RequestBody address,
            @Part("latitude") RequestBody latitude,
            @Part("longitude") RequestBody longitude,
            @Part("pricePerMinute") RequestBody pricePerMinute,
            @Part MultipartBody.Part image
    );

    @POST("spots")
    Call<ParkingSpot> createSpot(@Body ParkingSpot spot);

    @POST("bookings")
    Call<Booking> createBooking(@Body Booking booking);
}
