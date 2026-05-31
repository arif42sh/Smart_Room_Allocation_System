package com.bravo42.crpilot.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.RoomDatabase;
import com.bravo42.crpilot.model.Room;
import com.bravo42.crpilot.model.Booking;
import com.bravo42.crpilot.model.Teacher;
import com.bravo42.crpilot.model.RoutineItem;

@Database(entities = {Room.class, Booking.class, Teacher.class, RoutineItem.class}, version = 4, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract RoomDao roomDao();
    public abstract BookingDao bookingDao();
    public abstract TeacherDao teacherDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = androidx.room.Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "classroom_db")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
