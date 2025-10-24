package com.example.eventrsvp;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.eventrsvp.data.AppDatabase;
import com.example.eventrsvp.data.RSVP;

import java.util.List;

public class RSVPListActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rsvp_list);

        long eventId = getIntent().getLongExtra("eventId", -1);
        String eventTitle = getIntent().getStringExtra("eventTitle");

        TextView title = findViewById(R.id.rsvp_title);
        title.setText("RSVPs for: " + eventTitle);

        RecyclerView rv = findViewById(R.id.recycler_rsvps);
        rv.setLayoutManager(new LinearLayoutManager(this));

        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            List<RSVP> rsvps = db.rsvpDao().findForEvent(eventId);
            runOnUiThread(() -> rv.setAdapter(new RSVPAdapter(rsvps)));
        }).start();
    }
}
