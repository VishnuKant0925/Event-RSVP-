package com.example.eventrsvp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "UserProfile";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_PHONE = "user_phone";
    
    private EditText inputName, inputEmail, inputPhone;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        
        inputName = findViewById(R.id.input_profile_name);
        inputEmail = findViewById(R.id.input_profile_email);
        inputPhone = findViewById(R.id.input_profile_phone);
        Button btnSave = findViewById(R.id.btn_save_profile);
        
        // Load existing profile
        loadProfile();
        
        btnSave.setOnClickListener(v -> saveProfile());
    }
    
    private void loadProfile() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        inputName.setText(prefs.getString(KEY_NAME, ""));
        inputEmail.setText(prefs.getString(KEY_EMAIL, ""));
        inputPhone.setText(prefs.getString(KEY_PHONE, ""));
    }
    
    private void saveProfile() {
        String name = inputName.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();
        String phone = inputPhone.getText().toString().trim();
        
        if (name.isEmpty()) {
            inputName.setError("Name is required");
            return;
        }
        
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PHONE, phone);
        editor.apply();
        
        Toast.makeText(this, "Profile saved successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
    
    public static String getUserName(android.content.Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String name = prefs.getString(KEY_NAME, "");
        return name.isEmpty() ? "Guest User" : name;
    }
}
