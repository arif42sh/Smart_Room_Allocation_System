package com.bravo42.crpilot.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.bravo42.crpilot.model.Booking;
import java.util.List;

@Dao
public interface BookingDao {
    @Query("SELECT * FROM booking")
    LiveData<List<Booking>> getAllBookings();

    @Query("SELECT * FROM booking WHERE roomId = :roomId")
    LiveData<List<Booking>> getBookingsForRoom(String roomId);

    @Query("SELECT * FROM booking WHERE roomId = :roomId AND date = :date")
    LiveData<List<Booking>> getBookingsForRoomAndDate(String roomId, String date);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Booking booking);

    @Delete
    void delete(Booking booking);

    @Query("DELETE FROM booking")
    void deleteAll();
}
