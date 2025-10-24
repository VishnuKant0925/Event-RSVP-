package com.example.eventrsvp;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.eventrsvp.util.QRUtils;
import com.google.zxing.WriterException;

public class TicketActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket);

        String ticketCode = getIntent().getStringExtra("ticketCode");
        String eventTitle = getIntent().getStringExtra("eventTitle");

        TextView titleView = findViewById(R.id.ticket_title);
        ImageView qrView = findViewById(R.id.ticket_qr);

        titleView.setText("Ticket for: " + eventTitle);

        try {
            Bitmap qr = QRUtils.generateQRCode("TICKET:" + ticketCode, 500);
            qrView.setImageBitmap(qr);
        } catch (WriterException e) {
            e.printStackTrace();
        }
    }
}
