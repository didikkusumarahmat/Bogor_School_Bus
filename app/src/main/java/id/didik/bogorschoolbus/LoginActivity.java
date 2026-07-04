package id.didik.bogorschoolbus;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if already logged in
        SharedPreferences prefs = getSharedPreferences("BusPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        TextInputEditText etName = findViewById(R.id.etLoginName);
        TextInputEditText etNisn = findViewById(R.id.etLoginNisn);

        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String nisn = etNisn.getText() != null ? etNisn.getText().toString().trim() : "";

            if (name.isEmpty() || nisn.isEmpty()) {
                Toast.makeText(this, "Silakan isi Nama dan NISN!", Toast.LENGTH_SHORT).show();
            } else {
                prefs.edit()
                        .putBoolean("isLoggedIn", true)
                        .putString("nama", name)
                        .putString("nisn", nisn)
                        .apply();
                
                Toast.makeText(this, "Berhasil masuk!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        });
    }
}
