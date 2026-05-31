package com.bravo42.crpilot.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bravo42.crpilot.R;
import com.bravo42.crpilot.model.CR;
import java.util.List;

public class CRAdapter extends RecyclerView.Adapter<CRAdapter.CRViewHolder> {
    private List<CR> crList;

    public CRAdapter(List<CR> crList) {
        this.crList = crList;
    }

    @NonNull
    @Override
    public CRViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cr, parent, false);
        // return new CRViewHolder(view);
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull CRViewHolder holder, int position) {
    }

    @Override
    public int getItemCount() {
        return crList != null ? crList.size() : 0;
    }

    static class CRViewHolder extends RecyclerView.ViewHolder {
        public CRViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
