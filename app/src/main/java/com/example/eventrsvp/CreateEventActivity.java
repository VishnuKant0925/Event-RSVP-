package com.example.eventrsvp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eventrsvp.data.AppDatabase;
import com.example.eventrsvp.data.Event;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class CreateEventActivity extends AppCompatActivity {
    private Calendar eventCalendar = Calendar.getInstance();
    private Calendar deadlineCalendar = Calendar.getInstance();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);

        EditText title = findViewById(R.id.input_title);
        EditText desc = findViewById(R.id.input_description);
        EditText location = findViewById(R.id.input_location);
        EditText dateDisplay = findViewById(R.id.input_date);
        EditText deadlineDisplay = findViewById(R.id.input_deadline);
        EditText capacity = findViewById(R.id.input_capacity);
        Button btnCreate = findViewById(R.id.btn_create);
        
        // Make date fields non-editable, clickable to show picker
        dateDisplay.setFocusable(false);
        dateDisplay.setClickable(true);
        deadlineDisplay.setFocusable(false);
        deadlineDisplay.setClickable(true);
        
        // Set default values to current time + 1 day
        eventCalendar.add(Calendar.DAY_OF_MONTH, 1);
        deadlineCalendar.add(Calendar.HOUR, 12);
        dateDisplay.setText(dateFormat.format(eventCalendar.getTime()));
        deadlineDisplay.setText(dateFormat.format(deadlineCalendar.getTime()));
        
        // Event Date/Time Picker
        dateDisplay.setOnClickListener(v -> showDateTimePicker(true, dateDisplay));
        
        // Deadline Date/Time Picker  
        deadlineDisplay.setOnClickListener(v -> showDateTimePicker(false, deadlineDisplay));

        btnCreate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Input validation
                String titleStr = title.getText().toString().trim();
                String descStr = desc.getText().toString().trim();
                String locStr = location.getText().toString().trim();
                String capStr = capacity.getText().toString().trim();

                if (titleStr.isEmpty()) {
                    title.setError("Title required");
                    return;
                }
                if (capStr.isEmpty()) {
                    capacity.setError("Capacity required (0 for unlimited)");
                    return;
                }

                try {
                    long dt = eventCalendar.getTimeInMillis();
                    long dl = deadlineCalendar.getTimeInMillis();
                    int cap = Integer.parseInt(capStr);

                    if (dl > dt) {
                        Toast.makeText(CreateEventActivity.this, "Deadline must be before event date", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String uid = FirebaseAuth.getInstance().getCurrentUser() != null ? 
                                 FirebaseAuth.getInstance().getCurrentUser().getUid() : "local";
                    
                    Event e = new Event(titleStr, descStr, dt, dl, locStr, cap, uid);
                    AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                    
                    new Thread(() -> {
                        db.eventDao().insert(e);
                        runOnUiThread(() -> {
                            Toast.makeText(CreateEventActivity.this, 
                                "Event created successfully!", Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }).start();
                } catch (NumberFormatException ex) {
                    Toast.makeText(CreateEventActivity.this, 
                        "Invalid number format", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    
    private void showDateTimePicker(boolean isEventDate, EditText displayField) {
        Calendar calendar = isEventDate ? eventCalendar : deadlineCalendar;
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                
                // After date is picked, show time picker
                TimePickerDialog timePickerDialog = new TimePickerDialog(
                    this,
                    (timeView, hourOfDay, minute) -> {
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        calendar.set(Calendar.MINUTE, minute);
                        calendar.set(Calendar.SECOND, 0);
                        
                        // Update display
                        displayField.setText(dateFormat.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                );
                timePickerDialog.show();
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }
}
