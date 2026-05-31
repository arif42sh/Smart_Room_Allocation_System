package com.bravo42.crpilot.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bravo42.crpilot.R;
import com.bravo42.crpilot.model.Teacher;
import java.util.List;

public class TeacherAdapter extends RecyclerView.Adapter<TeacherAdapter.TeacherViewHolder> {
    private List<Teacher> teachers;

    public TeacherAdapter(List<Teacher> teachers) {
        this.teachers = teachers;
    }

    @NonNull
    @Override
    public TeacherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_teacher, parent, false);
        // return new TeacherViewHolder(view);
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull TeacherViewHolder holder, int position) {
    }

    @Override
    public int getItemCount() {
        return teachers != null ? teachers.size() : 0;
    }

    static class TeacherViewHolder extends RecyclerView.ViewHolder {
        public TeacherViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
