package com.example.eventrsvp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.eventrsvp.data.Event;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.VH> {
    public interface OnItemClickListener { void onItemClick(Event event); }
    public interface OnItemLongClickListener { void onItemLongClick(Event event); }
    
    private final List<Event> items;
    private final OnItemClickListener listener;
    private final OnItemLongClickListener longClickListener;

    public EventAdapter(List<Event> items, OnItemClickListener listener, OnItemLongClickListener longClickListener) { 
        this.items = items; 
        this.listener = listener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Event e = items.get(position);
        holder.title.setText(e.title);
        
        // Format date in a readable way
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        String formattedDate = sdf.format(new Date(e.dateTimeMillis));
        holder.date.setText(formattedDate);
        
        holder.itemView.setOnClickListener(v -> listener.onItemClick(e));
        holder.itemView.setOnLongClickListener(v -> {
            longClickListener.onItemLongClick(e);
            return true;
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, date;
        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            date = itemView.findViewById(R.id.date);
        }
    }
}
