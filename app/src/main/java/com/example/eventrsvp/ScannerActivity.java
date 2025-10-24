package com.example.eventrsvp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.eventrsvp.data.AppDatabase;
import com.example.eventrsvp.data.Event;
import com.example.eventrsvp.data.RSVP;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.CompoundBarcodeView;

import java.util.UUID;

public class ScannerActivity extends AppCompatActivity {
    private static final int CAMERA_PERMISSION_REQUEST = 100;
    private CompoundBarcodeView barcodeView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);
        barcodeView = findViewById(R.id.barcode_scanner);

        // Check camera permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST);
            } else {
                startScanning();
            }
        } else {
            startScanning();
        }
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startScanning();
            } else {
                Toast.makeText(this, "Camera permission required to scan QR codes", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }
    
    private void startScanning() {
        barcodeView.decodeSingle(result -> handleResult(result));
    }

    private void handleResult(BarcodeResult result) {
        if (result == null) {
            Toast.makeText(this, "Scan failed. Try again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        String text = result.getText();
        if (text != null && text.startsWith("EVENT:")) {
            // parse simple payload EVENT:<id>:HOST:<hostId>
            String[] parts = text.split(":");
            if (parts.length >= 2) {
                try {
                    long eventId = Long.parseLong(parts[1]);
                    new Thread(() -> {
                        try {
                            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                            Event e = db.eventDao().findById(eventId);
                            
                            if (e != null) {
                                // Get current Firebase user info
                                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                                String userId = user != null ? user.getUid() : "anonymous";
                                String displayName = ProfileActivity.getUserName(ScannerActivity.this);
                                
                                // create RSVP with unique ticket
                                String ticket = UUID.randomUUID().toString();
                                RSVP r = new RSVP(eventId, userId, displayName, ticket);
                                db.rsvpDao().insert(r);
                                runOnUiThread(() -> {
                                    Toast.makeText(this, "RSVP created!", Toast.LENGTH_SHORT).show();
                                    // Launch ticket activity
                                    Intent intent = new Intent(ScannerActivity.this, TicketActivity.class);
                                    intent.putExtra("ticketCode", ticket);
                                    intent.putExtra("eventTitle", e.title);
                                    startActivity(intent);
                                    finish();
                                });
                            } else {
                                runOnUiThread(() -> {
                                    Toast.makeText(ScannerActivity.this, "Event not found", Toast.LENGTH_SHORT).show();
                                    finish();
                                });
                            }
                        } catch (Exception ex) {
                            runOnUiThread(() -> {
                                Toast.makeText(ScannerActivity.this, "Error creating RSVP", Toast.LENGTH_SHORT).show();
                                finish();
                            });
                        }
                    }).start();
                } catch (NumberFormatException ex) {
                    Toast.makeText(this, "Invalid QR code format", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } else {
                Toast.makeText(this, "Invalid QR code", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "Not an event QR code", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        barcodeView.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        barcodeView.pause();
    }
}
