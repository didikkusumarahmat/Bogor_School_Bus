package id.didik.bogorschoolbus;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Random;

public class FareFragment extends Fragment {

    private Spinner spinnerSchool, spinnerPickup;
    private TextView tvDistance, tvFare;
    private View rootView;

    private final String[] schools = {
            "Pilih Sekolah Tujuan...",
            "SMAN 1 Bogor", "SMAN 2 Bogor", "SMAN 3 Bogor", "SMAN 5 Bogor",
            "SMAN 6 Bogor", "SMAN 9 Bogor", "SMAN 10 Bogor",
            "SMPN 1 Bogor", "SMPN 5 Kota Bogor", "SMPN 9 Bogor",
            "SMPN 12 Bogor", "SMPN 13 Bogor", "SMPN 14 Bogor", "SMPN 18 Bogor",
            "SDN Cibuluh 1", "SDN Pakuan Bogor", "SDN Julang Bogor", "SDN Semplak 2"
    };

    private final String[] pickupPoints = {
            "Pilih Titik Penjemputan...",
            "Halte BisKita Juanda",
            "Pertigaan Kompleks Budi Agung",
            "Halte BisKita Pajajaran / Pangrango Plaza",
            "Area Lapangan Manunggal",
            "Depan Kompleks GOR Ahmad Yani",
            "Taman Air Mancur",
            "Halte Seberang Lotte Mart Yasmin",
            "Lapangan GOR Dadali",
            "Jembatan Otista / Katulampa",
            "Stadion GOR Pemuda",
            "Taman Kencana",
            "RS Marzuki Mahdi / SPBU Semeru",
            "Plaza Jambu Dua",
            "Simpang Tol BORR",
            "Gerbang Universitas Pakuan",
            "Taman Heulang",
            "Lanud Atang Sendjaja / Semplak"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_fare, container, false);

        spinnerSchool = rootView.findViewById(R.id.spinnerSchool);
        spinnerPickup = rootView.findViewById(R.id.spinnerPickup);
        tvDistance = rootView.findViewById(R.id.tvDistance);
        tvFare = rootView.findViewById(R.id.tvFare);

        if (getContext() != null) {
            ArrayAdapter<String> adapterSchool = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, schools);
            adapterSchool.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerSchool.setAdapter(adapterSchool);

            ArrayAdapter<String> adapterPickup = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, pickupPoints);
            adapterPickup.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerPickup.setAdapter(adapterPickup);
        }

        rootView.findViewById(R.id.btnCalculateFare).setOnClickListener(v -> {
            int posSchool = spinnerSchool.getSelectedItemPosition();
            int posPickup = spinnerPickup.getSelectedItemPosition();
            
            if (posSchool == 0 || posPickup == 0) {
                Toast.makeText(getContext(), "Pilih Titik Penjemputan dan Sekolah!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Simulasi perhitungan jarak
            float distanceKm = 1.0f + new Random().nextFloat() * 14.0f;
            int fare;
            if (distanceKm <= 5.0f) {
                fare = 2000;
            } else if (distanceKm <= 10.0f) {
                fare = 3500;
            } else {
                fare = 5000;
            }

            String distanceStr = String.format(java.util.Locale.getDefault(), "%.1f", distanceKm);
            tvDistance.setText("Jarak: " + distanceStr + " km");
            tvFare.setText("Estimasi Tarif: Rp " + fare);
        });

        return rootView;
    }
}
