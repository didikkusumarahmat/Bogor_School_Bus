package id.didik.bogorschoolbus;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.net.URLEncoder;

public class LostFoundActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lost_found);

        EditText etItemName = findViewById(R.id.etItemName);
        EditText etBusRoute = findViewById(R.id.etBusRoute);
        EditText etItemDesc = findViewById(R.id.etItemDesc);

        findViewById(R.id.btnBackLost).setOnClickListener(v -> finish());

        findViewById(R.id.btnSubmitReport).setOnClickListener(v -> {
            String name = etItemName.getText().toString();
            String route = etBusRoute.getText().toString();
            String desc = etItemDesc.getText().toString();

            if (name.isEmpty() || route.isEmpty() || desc.isEmpty()) {
                Toast.makeText(this, "Harap lengkapi semua data laporan.", Toast.LENGTH_SHORT).show();
                return;
            }

            sendToWhatsApp(name, route, desc);
        });
    }

    private void sendToWhatsApp(String name, String route, String desc) {
        String phoneNumber = "6281381770802";
        String message = "Halo Operator Bus Sekolah Bogor,\n\nSaya ingin melaporkan barang tertinggal:\n" +
                "- Nama Barang: " + name + "\n" +
                "- Koridor Bus: " + route + "\n" +
                "- Ciri-ciri: " + desc + "\n\nMohon dibantu pengecekannya. Terima kasih.";

        try {
            String url = "https://api.whatsapp.com/send?phone=" + phoneNumber + "&text=" + URLEncoder.encode(message, "UTF-8");
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
            
            Toast.makeText(this, "Membuka WhatsApp...", Toast.LENGTH_SHORT).show();
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Gagal membuka WhatsApp. Pastikan aplikasi terpasang.", Toast.LENGTH_SHORT).show();
        }
    }
}
