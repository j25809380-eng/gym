package com.example.sportsvenuebooking.network;

import com.example.sportsvenuebooking.model.*;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {
    @POST("api/login")
    Call<User> login(@Body LoginRequest request);

    @GET("api/venues")
    Call<List<Venue>> getVenues();

    @GET("api/venues/{id}")
    Call<Venue> getVenueDetail(@Path("id") String venueId);

    @GET("api/venues/{venueId}/sessions")
    Call<List<Session>> getVenueSessions(@Path("venueId") String venueId, @Query("date") String date);

    @POST("api/orders")
    Call<Order> createOrder(@Body Order order);

    @GET("api/orders/user/{userId}")
    Call<List<Order>> getUserOrders(@Path("userId") String userId);

    @PUT("api/orders/{id}/status")
    Call<Order> updateOrderStatus(@Path("id") String orderId, @Body OrderStatusUpdate update);

    @POST("api/reviews")
    Call<Review> submitReview(@Body Review review);

    @GET("api/venues/{venueId}/reviews")
    Call<List<Review>> getVenueReviews(@Path("venueId") String venueId);
}
