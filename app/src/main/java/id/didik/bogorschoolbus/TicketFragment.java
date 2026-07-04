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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class TicketFragment extends Fragment {

    private Spinner spinnerSchool, spinnerPickup;
    private TextView tvDistance, tvFare, tvTicketDate, tvTicketRoute, tvTicketStatus;
    private TextView tvTicketId, tvTicketPassengerName, tvTicketValidity;
    private View cardGeneratedTicket;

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
            "Halte BisKita Juanda", "Pertigaan Kompleks Budi Agung",
            "Halte BisKita Pajajaran / Pangrango Plaza", "Area Lapangan Manunggal",
            "Depan Kompleks GOR Ahmad Yani", "Taman Air Mancur",
            "Halte Seberang Lotte Mart Yasmin", "Lapangan GOR Dadali",
            "Jembatan Otista / Katulampa", "Stadion GOR Pemuda",
            "Taman Kencana", "RS Marzuki Mahdi / SPBU Semeru",
            "Plaza Jambu Dua", "Simpang Tol BORR", "Gerbang Universitas Pakuan",
            "Taman Heulang", "Lanud Atang Sendjaja / Semplak"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_ticket, container, false);

        spinnerSchool = rootView.findViewById(R.id.spinnerSchool);
        spinnerPickup = rootView.findViewById(R.id.spinnerPickup);
        tvDistance = rootView.findViewById(R.id.tvDistance);
        tvFare = rootView.findViewById(R.id.tvFare);
        
        cardGeneratedTicket = rootView.findViewById(R.id.cardGeneratedTicket);
        tvTicketDate = rootView.findViewById(R.id.tvTicketDate);
        tvTicketRoute = rootView.findViewById(R.id.tvTicketRoute);
        tvTicketStatus = rootView.findViewById(R.id.tvTicketStatus);
        tvTicketId = rootView.findViewById(R.id.tvTicketId);
        tvTicketPassengerName = rootView.findViewById(R.id.tvTicketPassengerName);
        tvTicketValidity = rootView.findViewById(R.id.tvTicketValidity);

        if (getContext() != null) {
            ArrayAdapter<String> adapterSchool = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, schools);
            adapterSchool.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerSchool.setAdapter(adapterSchool);

            ArrayAdapter<String> adapterPickup = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, pickupPoints);
            adapterPickup.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerPickup.setAdapter(adapterPickup);
        }

        rootView.findViewById(R.id.btnGenerateTicket).setOnClickListener(v -> generateTicket());

        return rootView;
    }

    private double calculateRealDistance(int pickupPos, int schoolPos) {
        // Koordinat Presisi Lokasi Penjemputan di Bogor
        double[][] pickupCoords = {
                {0, 0}, 
                {-6.597621, 106.799534}, // Halte Juanda
                {-6.558356, 106.793744}, // Budi Agung
                {-6.602521, 106.805532}, // Pajajaran
                {-6.586612, 106.784743}, // Manunggal
                {-6.583421, 106.797231}, // GOR Ahmad Yani
                {-6.583011, 106.796012}, // Air Mancur
                {-6.557521, 106.772031}, // Lotte Mart Yasmin
                {-6.578021, 106.799012}, // GOR Dadali
                {-6.601500, 106.802800}, // Jembatan Otista
                {-6.568021, 106.795012}, // GOR Pemuda
                {-6.591021, 106.805012}, // Taman Kencana
                {-6.587021, 106.775012}, // RS Marzuki Mahdi
                {-6.574021, 106.807012}, // Plaza Jambu Dua
                {-6.560021, 106.810012}, // Simpang Tol BORR
                {-6.606021, 106.812012}, // Univ Pakuan
                {-6.581021, 106.803012}, // Taman Heulang
                {-6.545021, 106.755012}  // Lanud Atang Sendjaja
        };

        // Koordinat Presisi Sekolah di Bogor
        double[][] schoolCoords = {
                {0, 0},
                {-6.596950, 106.798320}, // SMAN 1
                {-6.561520, 106.793540}, // SMAN 2
                {-6.605021, 106.808012}, // SMAN 3
                {-6.586021, 106.785012}, // SMAN 5
                {-6.563021, 106.803012}, // SMAN 6
                {-6.618021, 106.808012}, // SMAN 9
                {-6.559521, 106.772531}, // SMAN 10
                {-6.590021, 106.797012}, // SMPN 1
                {-6.608021, 106.810012}, // SMPN 5
                {-6.595021, 106.815012}, // SMPN 9
                {-6.550521, 106.815012}, // SMPN 12
                {-6.575021, 106.775012}, // SMPN 13
                {-6.635021, 106.800012}, // SMPN 14
                {-6.615021, 106.765012}, // SMPN 18
                {-6.565021, 106.812012}, // SDN Cibuluh 1
                {-6.615021, 106.820012}, // SDN Pakuan
                {-6.578021, 106.805012}, // SDN Julang
                {-6.545021, 106.755012}  // SDN Semplak 2
        };

        if (pickupPos >= pickupCoords.length || schoolPos >= schoolCoords.length) return 5.0;

        double lat1 = pickupCoords[pickupPos][0];
        double lon1 = pickupCoords[pickupPos][1];
        double lat2 = schoolCoords[schoolPos][0];
        double lon2 = schoolCoords[schoolPos][1];

        double R = 6371; // Radius bumi km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = R * c;

        // Faktor lekukan jalan raya (Multiplier) ditingkatkan menjadi 1.6x 
        // untuk mengakomodasi Sistem Satu Arah (SSA) Bogor yang memutar
        return distance * 1.6;
    }

    private void generateTicket() {
        int posSchool = spinnerSchool.getSelectedItemPosition();
        int posPickup = spinnerPickup.getSelectedItemPosition();
        
        if (posSchool == 0 || posPickup == 0) {
            Toast.makeText(getContext(), "Pilih Titik Penjemputan dan Sekolah Tujuan terlebih dahulu!", Toast.LENGTH_SHORT).show();
            return;
        }

        float distanceKm = (float) calculateRealDistance(posPickup, posSchool);
        
        // Pembulatan minimum jarak untuk rute sangat dekat agar tetap logis bagi bus
        if (distanceKm < 1.5f) distanceKm = 1.5f + new Random().nextFloat();

        int fare;
        if (distanceKm <= 5.0f) fare = 2000;
        else if (distanceKm <= 10.0f) fare = 3500;
        else fare = 5000;

        String distanceStr = String.format(Locale.getDefault(), "%.1f", distanceKm);
        tvDistance.setText("Jarak tempuh: " + distanceStr + " km");
        tvFare.setText("Tarif: Rp " + fare);

        String pickupName = pickupPoints[posPickup];
        String schoolName = schools[posSchool];

        String dateStr = new SimpleDateFormat("dd MMM yyyy - HH:mm", Locale.getDefault()).format(new Date());
        String ticketId = "BSB-2026-" + (1000 + new Random().nextInt(9000));
        
        android.content.SharedPreferences prefs = getContext().getSharedPreferences("BusPrefs", android.content.Context.MODE_PRIVATE);
        String passengerName = prefs.getString("nama", "PELAJAR BOGOR");

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MINUTE, 30);
        String validityStr = "Berlaku hingga: " + new SimpleDateFormat("HH:mm", Locale.getDefault()).format(cal.getTime());

        tvTicketId.setText("ID: " + ticketId);
        tvTicketDate.setText(dateStr);
        tvTicketPassengerName.setText(passengerName.toUpperCase());
        tvTicketRoute.setText(pickupName + " -> " + schoolName);
        tvTicketStatus.setText("LUNAS - Rp " + fare);
        tvTicketValidity.setText(validityStr);

        cardGeneratedTicket.setVisibility(View.VISIBLE);
        saveTripToHistory(pickupName + " -> " + schoolName, dateStr, "Rp " + fare);
        Toast.makeText(getContext(), "Tiket Berhasil Diterbitkan!", Toast.LENGTH_SHORT).show();
    }

    private void saveTripToHistory(String route, String date, String fare) {
        if (getContext() == null) return;
        android.content.SharedPreferences prefs = getContext().getSharedPreferences("BusPrefs", android.content.Context.MODE_PRIVATE);
        String tripData = route + "|" + date + "|" + fare;
        String history = prefs.getString("trip_history", "");
        if (history.isEmpty()) {
            history = tripData;
        } else {
            history = tripData + ";" + history;
        }
        prefs.edit().putString("trip_history", history).apply();
    }
}
