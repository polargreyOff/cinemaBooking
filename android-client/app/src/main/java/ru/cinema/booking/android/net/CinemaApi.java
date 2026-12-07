package ru.cinema.booking.android.net;

import ru.cinema.booking.android.model.*;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.*;

public interface CinemaApi {
    @POST("auth/login") Call<User> login(@Body Map<String, String> credentials);
    @POST("auth/register") Call<User> register(@Body Map<String, String> values);
    @GET("auth/me") Call<User> me();
    @POST("auth/logout") Call<Void> logout();

    @GET("movies") Call<List<Movie>> movies();
    @POST("movies") Call<Movie> createMovie(@Body Map<String, Object> values);
    @PATCH("movies/{id}") Call<Movie> updateMovie(@Path("id") long id, @Body Map<String, Object> values);
    @DELETE("movies/{id}") Call<Void> deleteMovie(@Path("id") long id);

    @GET("halls") Call<List<Hall>> halls();
    @POST("halls") Call<Hall> createHall(@Body Map<String, Integer> values);
    @PATCH("halls/{id}") Call<Hall> updateHall(@Path("id") long id, @Body Map<String, Integer> values);
    @DELETE("halls/{id}") Call<Void> deleteHall(@Path("id") long id);
    @POST("halls/{id}/seats/generate") Call<List<SeatOption>> generateSeats(
            @Path("id") long id, @Body Map<String, Integer> values);

    @GET("sessions") Call<SessionPage> sessions(@Query("movieTitle") String title,
            @Query("date") String date, @Query("page") int page, @Query("size") int size,
            @Query("sort") String sort, @Query("direction") String direction);
    @GET("sessions/{id}/seats") Call<List<SeatOption>> seats(@Path("id") long sessionId);
    @POST("sessions") Call<Session> createSession(@Body Map<String, Object> values);
    @PATCH("sessions/{id}") Call<Session> updateSession(@Path("id") long id, @Body Map<String, Object> values);
    @DELETE("sessions/{id}") Call<Void> deleteSession(@Path("id") long id);

    @GET("bookings/my") Call<List<Booking>> myBookings();
    @POST("bookings") Call<Booking> book(@Body Map<String, Long> values);
    @DELETE("bookings/{id}") Call<Void> cancelBooking(@Path("id") long id);
}
