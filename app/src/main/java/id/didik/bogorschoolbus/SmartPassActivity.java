package id.didik.bogorschoolbus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SmartPassActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_smart_pass);

        TextView btnBack = findViewById(R.id.btnBackPass);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Connect to SharedPreferences to show real profile data
        android.content.SharedPreferences prefs = getSharedPreferences("BusPrefs", MODE_PRIVATE);
        String name = prefs.getString("nama", "Pelajar");
        String school = prefs.getString("sekolah", "Sekolah Belum Diatur");

        TextView tvName = findViewById(R.id.tvStudentName);
        if (tvName != null) {
            tvName.setText(name.toUpperCase());
        }

        TextView tvSchool = findViewById(R.id.tvSchoolName);
        if (tvSchool != null) {
            tvSchool.setText(school.toUpperCase());
        }

        String saldo = prefs.getString("saldo", "Rp 50.000");
        TextView tvBalance = findViewById(R.id.tvBalance);
        if (tvBalance != null) {
            tvBalance.setText(saldo);
        }

        findViewById(R.id.btnHistory).setOnClickListener(v -> {
            startActivity(new Intent(this, TravelHistoryActivity.class));
        });
    }
}
