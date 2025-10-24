package com.example.eventrsvp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.eventrsvp.data.AppDatabase;
import com.example.eventrsvp.data.RSVP;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.CompoundBarcodeView;

public class HostCheckInActivity extends AppCompatActivity {
    private static final int CAMERA_PERMISSION_REQUEST = 101;
    private CompoundBarcodeView barcodeView;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_host_checkin);
        
        barcodeView = findViewById(R.id.barcode_scanner);
        statusText = findViewById(R.id.status_text);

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
                Toast.makeText(this, "Camera permission required for check-in", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }
    
    private void startScanning() {
        barcodeView.decodeContinuous(result -> {
            if (result == null) return;
            
            String ticket = result.getText();
            if (ticket != null && ticket.startsWith("TICKET:")) {
                String ticketCode = ticket.replace("TICKET:", "");
                new Thread(() -> {
                    try {
                        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                        RSVP rsvp = db.rsvpDao().findByTicket(ticketCode);
                        
                        if (rsvp != null) {
                            if (rsvp.checkedIn) {
                                runOnUiThread(() -> {
                                    statusText.setText("Already checked in: " + rsvp.displayName);
                                    Toast.makeText(this, "Already checked in", Toast.LENGTH_SHORT).show();
                                });
                            } else {
                                rsvp.checkedIn = true;
                                db.rsvpDao().update(rsvp);
                                runOnUiThread(() -> {
                                    statusText.setText("✓ Checked in: " + rsvp.displayName);
                                    Toast.makeText(this, "Success!", Toast.LENGTH_SHORT).show();
                                });
                            }
                        } else {
                            runOnUiThread(() -> {
                                statusText.setText("✗ Invalid ticket");
                                Toast.makeText(this, "Invalid ticket", Toast.LENGTH_SHORT).show();
                            });
                        }
                    } catch (Exception ex) {
                        runOnUiThread(() -> {
                            statusText.setText("Error checking ticket");
                            Toast.makeText(this, "Error: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
                        });
                    }
                }).start();
            } else {
                runOnUiThread(() -> {
                    statusText.setText("Scan a valid ticket QR code");
                    Toast.makeText(this, "Not a valid ticket QR", Toast.LENGTH_SHORT).show();
                });
            }
        });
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
