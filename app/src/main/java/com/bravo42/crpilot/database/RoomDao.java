package com.bravo42.crpilot.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.bravo42.crpilot.model.Room;
import java.util.List;

@Dao
public interface RoomDao {
    @Query("SELECT * FROM room")
    LiveData<List<Room>> getAllRooms();

    @Query("SELECT * FROM room WHERE roomNumber LIKE :searchQuery")
    LiveData<List<Room>> searchRooms(String searchQuery);

    @Query("SELECT * FROM room WHERE isAvailable = 1")
    LiveData<List<Room>> getAvailableRooms();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Room room);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Room> rooms);
}
