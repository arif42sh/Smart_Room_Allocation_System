package com.bravo42.crpilot.api;

import com.bravo42.crpilot.model.Booking;
import com.bravo42.crpilot.model.CR;
import com.bravo42.crpilot.model.LoginRequest;
import com.bravo42.crpilot.model.Notification;
import com.bravo42.crpilot.model.Room;
import com.bravo42.crpilot.model.RoutineItem;
import com.bravo42.crpilot.model.Teacher;
import com.bravo42.crpilot.model.User;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Query;
import retrofit2.http.PUT;

public interface ApiService {
    @POST("login.php")
    Call<ApiResponse<User>> login(
            @Body LoginRequest request
    );

    @POST("login.php?action=recover-password")
    Call<ApiResponse<Map<String, Object>>> recoverPassword(
            @Body Map<String, String> request
    );

    @PATCH("login.php?action=change-password")
    Call<ApiResponse<Void>> changePassword(
            @Body Map<String, String> request
    );

    @GET("rooms.php")
    Call<ApiResponse<List<Room>>> getRooms();

    @GET("teachers.php")
    Call<ApiResponse<List<Teacher>>> getTeachers();

    @GET("teachers.php")
    Call<ApiResponse<Teacher>> getTeacher(@Query("id") String teacherId);

    @GET("notifications.php")
    Call<ApiResponse<List<Notification>>> getNotifications(@Query("user_id") String userId);

    @GET("bookings.php")
    Call<ApiResponse<List<Booking>>> getBookings(
            @Query("user_id") String userId,
            @Query("room_id") String roomId,
            @Query("date") String date
    );

    @POST("bookings.php")
    Call<ApiResponse<Map<String, Object>>> bookRoom(@Body Booking booking);

    @PATCH("bookings.php")
    Call<ApiResponse<Void>> updateBookingStatus(
            @Query("id") String bookingId,
            @Body Map<String, String> request
    );

    @GET("cr.php")
    Call<ApiResponse<List<CR>>> getCRs();

    @GET("cr.php")
    Call<ApiResponse<CR>> getCR(@Query("id") String crId);

    @PUT("cr.php")
    Call<ApiResponse<Void>> updateCR(@Query("id") String crId, @Body CR cr);

    @GET("routine.php")
    Call<ApiResponse<List<RoutineItem>>> getRoutine(@Query("room_id") String roomId, @Query("day") String day);
}
