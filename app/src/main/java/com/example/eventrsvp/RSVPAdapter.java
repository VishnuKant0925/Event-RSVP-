package com.example.eventrsvp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.eventrsvp.data.RSVP;
import java.util.List;

public class RSVPAdapter extends RecyclerView.Adapter<RSVPAdapter.VH> {
    private final List<RSVP> items;

    public RSVPAdapter(List<RSVP> items) { 
        this.items = items; 
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_rsvp, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        RSVP r = items.get(position);
        holder.name.setText(r.displayName);
        holder.status.setText(r.checkedIn ? "Checked In" : "Not checked in");
    }

    @Override
    public int getItemCount() { 
        return items.size(); 
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, status;
        VH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.rsvp_name);
            status = itemView.findViewById(R.id.rsvp_status);
        }
    }
}
