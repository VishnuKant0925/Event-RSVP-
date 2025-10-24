package com.example.eventrsvp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.eventrsvp.data.AppDatabase;
import com.example.eventrsvp.data.Event;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventDetailsActivity extends AppCompatActivity {
    
    private long eventId;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);
        
        // Get event ID from intent
        eventId = getIntent().getLongExtra("eventId", -1);
        if (eventId == -1) {
            Toast.makeText(this, "Invalid event", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Load and display event details
        loadEventDetails();
        
        // Setup buttons
        Button btnGenerateInvite = findViewById(R.id.btn_generate_invite);
        Button btnViewRsvps = findViewById(R.id.btn_view_rsvps);
        Button btnBack = findViewById(R.id.btn_back);
        
        btnGenerateInvite.setOnClickListener(v -> {
            Intent intent = new Intent(this, InviteActivity.class);
            intent.putExtra("eventId", eventId);
            startActivity(intent);
        });
        
        btnViewRsvps.setOnClickListener(v -> {
            Intent intent = new Intent(this, RSVPListActivity.class);
            intent.putExtra("eventId", eventId);
            startActivity(intent);
        });
        
        btnBack.setOnClickListener(v -> finish());
    }
    
    private void loadEventDetails() {
        new Thread(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                Event event = db.eventDao().findById(eventId);
                
                if (event == null) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Event not found", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                    return;
                }
                
                // Get RSVP count
                int rsvpCount = db.rsvpDao().findForEvent(eventId).size();
                
                // Format dates
                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
                String eventDate = dateFormat.format(new Date(event.dateTimeMillis));
                String deadlineDate = dateFormat.format(new Date(event.deadlineMillis));
                
                // Update UI on main thread
                runOnUiThread(() -> {
                    TextView tvTitle = findViewById(R.id.tv_event_title);
                    TextView tvDescription = findViewById(R.id.tv_event_description);
                    TextView tvLocation = findViewById(R.id.tv_event_location);
                    TextView tvDateTime = findViewById(R.id.tv_event_datetime);
                    TextView tvDeadline = findViewById(R.id.tv_event_deadline);
                    TextView tvCapacity = findViewById(R.id.tv_event_capacity);
                    
                    tvTitle.setText(event.title);
                    tvDescription.setText(event.description);
                    tvLocation.setText(event.location);
                    tvDateTime.setText("📅 " + eventDate);
                    tvDeadline.setText("⏰ RSVP Deadline: " + deadlineDate);
                    tvCapacity.setText("👥 " + rsvpCount + " / " + event.capacity + " RSVPs");
                });
                
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error loading event details: " + e.getMessage(), 
                                 Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
}
