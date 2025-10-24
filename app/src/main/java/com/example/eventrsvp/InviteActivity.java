package com.example.eventrsvp;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eventrsvp.data.AppDatabase;
import com.example.eventrsvp.data.Event;
import com.example.eventrsvp.util.QRUtils;
import com.example.eventrsvp.util.ShareUtils;
import com.google.zxing.WriterException;

public class InviteActivity extends AppCompatActivity {
    private Bitmap qrBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invite);

        long eventId = getIntent().getLongExtra("eventId", -1);
        
        if (eventId == -1) {
            Toast.makeText(this, "Error: Invalid event ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        ImageView qrView = findViewById(R.id.qr_image);
        Button btnShare = findViewById(R.id.btn_share);

        new Thread(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                Event e = db.eventDao().findById(eventId);
                
                if (e != null) {
                    String payload = "EVENT:" + e.id + ":HOST:" + e.hostUserId;
                    try {
                        qrBitmap = QRUtils.generateQRCode(payload, 600);
                        runOnUiThread(() -> qrView.setImageBitmap(qrBitmap));
                    } catch (WriterException ex) {
                        runOnUiThread(() -> {
                            Toast.makeText(InviteActivity.this, "Error generating QR code", Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }
                } else {
                    runOnUiThread(() -> {
                        Toast.makeText(InviteActivity.this, "Event not found", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
            } catch (Exception ex) {
                runOnUiThread(() -> {
                    Toast.makeText(InviteActivity.this, "Error loading event", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        }).start();

        btnShare.setOnClickListener(v -> {
            if (qrBitmap != null) {
                try {
                    ShareUtils.shareBitmap(InviteActivity.this, qrBitmap, "event_invite.png");
                } catch (Exception e) {
                    Toast.makeText(InviteActivity.this, "Error sharing QR code", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(InviteActivity.this, "QR code not ready yet", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
