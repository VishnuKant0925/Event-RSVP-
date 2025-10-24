package com.example.eventrsvp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventrsvp.data.AppDatabase;
import com.example.eventrsvp.data.Event;

import java.util.List;

public class EventListActivity extends AppCompatActivity implements EventAdapter.OnItemClickListener, EventAdapter.OnItemLongClickListener {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_list);

        RecyclerView rv = findViewById(R.id.recycler_events);
        rv.setLayoutManager(new LinearLayoutManager(this));

        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            List<Event> events = db.eventDao().getAll();
            runOnUiThread(() -> rv.setAdapter(new EventAdapter(events, this, this)));
        }).start();
    }

    @Override
    public void onItemClick(Event event) {
        Intent i = new Intent(this, EventDetailsActivity.class);
        i.putExtra("eventId", event.id);
        startActivity(i);
    }

    @Override
    public void onItemLongClick(Event event) {
        Intent i = new Intent(this, RSVPListActivity.class);
        i.putExtra("eventId", event.id);
        i.putExtra("eventTitle", event.title);
        startActivity(i);
    }
}
