package com.example.eventrsvp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.eventrsvp.data.AppDatabase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Check auth status
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            // go to login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Initialize DB (simple lazy access)
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());

        // Wire navigation buttons
        Button btnProfile = findViewById(R.id.btn_profile);
        Button btnCreateEvent = findViewById(R.id.btn_create_event);
        Button btnViewEvents = findViewById(R.id.btn_view_events);
        Button btnScanInvite = findViewById(R.id.btn_scan_invite);
        Button btnHostCheckIn = findViewById(R.id.btn_host_checkin);

        btnProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        btnCreateEvent.setOnClickListener(v -> startActivity(new Intent(this, CreateEventActivity.class)));
        btnViewEvents.setOnClickListener(v -> startActivity(new Intent(this, EventListActivity.class)));
        btnScanInvite.setOnClickListener(v -> startActivity(new Intent(this, ScannerActivity.class)));
        btnHostCheckIn.setOnClickListener(v -> startActivity(new Intent(this, HostCheckInActivity.class)));
    }
}
