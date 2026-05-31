package com.bravo42.crpilot.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.bravo42.crpilot.model.Teacher;
import com.bravo42.crpilot.model.RoutineItem;
import java.util.List;

@Dao
public interface TeacherDao {
    @Query("SELECT * FROM teacher")
    LiveData<List<Teacher>> getAllTeachers();

    @Query("SELECT * FROM teacher WHERE id = :teacherId")
    LiveData<Teacher> getTeacherById(String teacherId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertTeacher(Teacher teacher);

    @Query("SELECT * FROM routine WHERE teacherId = :teacherId")
    LiveData<List<RoutineItem>> getRoutineForTeacher(String teacherId);

    @Query("SELECT * FROM routine WHERE teacherId = :teacherId AND dayOfWeek = :day")
    LiveData<List<RoutineItem>> getRoutineForTeacherAndDay(String teacherId, String day);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRoutine(RoutineItem item);
}
