package id.didik.bogorschoolbus;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Calendar;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private View rootView;
    private TextView tvBusEta, tvNextStop, tvBusId;
    private android.os.Handler handler = new android.os.Handler();
    private int etaMinutes = 12;
    private int stopIndex = 0;

    private final String[] busStops = {
            "Halte Jambu Dua",
            "Halte Taman Kencana",
            "Halte RS PMI / IPB",
            "Halte Cidangiang",
            "Halte Terminal Baranangsiang",
            "Halte Otista",
            "Halte Balai Kota"
    };

    private Runnable liveTrackerRunnable = new Runnable() {
        @Override
        public void run() {
            if (getActivity() == null || getView() == null) return;

            // Update ETA
            if (etaMinutes > 1) {
                etaMinutes--;
            } else {
                etaMinutes = 15; // Reset simulation
                stopIndex = (stopIndex + 1) % busStops.length;
            }

            if (tvBusEta != null) tvBusEta.setText("Estimasi tiba: " + etaMinutes + " Menit lagi");
            if (tvNextStop != null) tvNextStop.setText("Halte Berikutnya: " + busStops[stopIndex]);
            
            // Variasi ID Bus agar terlihat ada beberapa armada
            if (tvBusId != null) {
                String id = (etaMinutes % 2 == 0) ? "BSB-042 (Koridor 1)" : "BSB-015 (Koridor 1)";
                tvBusId.setText("Bus ID: " + id);
            }

            handler.postDelayed(this, 30000); // Update every 30 seconds for smoother feel
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_home, container, false);

        if (getActivity() != null) {
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(getActivity());
        }

        TextView tvWelcome = rootView.findViewById(R.id.tvWelcome);
        tvBusEta = rootView.findViewById(R.id.tvBusEta);
        tvNextStop = rootView.findViewById(R.id.tvNextStop);
        tvBusId = rootView.findViewById(R.id.tvBusId);
        
        if (getContext() != null) {
            SharedPreferences prefs = getContext().getSharedPreferences("BusPrefs", Context.MODE_PRIVATE);
            String name = prefs.getString("nama", "Pelajar");
            tvWelcome.setText("Halo, " + name + "!");
        }

        setupFeatureDropAlarm();
        setupFeatureOpenTicket();
        setupFeatureSOS();
        setupFeatureLiveGPS();
        setupFeatureMiniBoxes();
        setupFeatureSmartPass();

        // Start Live Tracking Simulation
        handler.post(liveTrackerRunnable);

        return rootView;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(liveTrackerRunnable);
    }

    private void setupFeatureMiniBoxes() {
        rootView.findViewById(R.id.cardInfo).setOnClickListener(v -> {
            if (getActivity() != null) {
                startActivity(new Intent(getActivity(), InfoActivity.class));
            }
        });
        
        rootView.findViewById(R.id.cardLost).setOnClickListener(v -> {
            if (getActivity() != null) {
                startActivity(new Intent(getActivity(), LostFoundActivity.class));
            }
        });
        
        rootView.findViewById(R.id.cardWeather).setOnClickListener(v -> {
            if (getActivity() != null) {
                startActivity(new Intent(getActivity(), WeatherActivity.class));
            }
        });
    }

    private void setupFeatureSmartPass() {
        rootView.findViewById(R.id.cardSmartPass).setOnClickListener(v -> {
            if (getActivity() != null) {
                startActivity(new Intent(getActivity(), SmartPassActivity.class));
            }
        });
    }

    private void setupFeatureLiveGPS() {
        rootView.findViewById(R.id.btnLiveGps).setOnClickListener(v -> {
            Toast.makeText(getContext(), "Menghubungkan ke GPS Bus...", Toast.LENGTH_SHORT).show();
            try {
                // Koordinat Halte Balai Kota Bogor sebagai pusat pantauan
                Uri gmmIntentUri = Uri.parse("geo:-6.5948,106.7992?q=Halte+BisKita+Balai+Kota+Bogor");
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Aplikasi Maps tidak ditemukan.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupFeatureDropAlarm() {
        final android.widget.NumberPicker np = rootView.findViewById(R.id.npMinutes);
        if (np != null) {
            np.setMinValue(1);
            np.setMaxValue(60);
            np.setValue(5); // Default 5 menit
        }

        rootView.findViewById(R.id.btnSetAlarmScrolled).setOnClickListener(v -> {
            if (np != null) {
                setAlarm(np.getValue());
            }
        });
        
        rootView.findViewById(R.id.btnTimePicker).setOnClickListener(v -> showTimePicker());
    }

    private void showTimePicker() {
        if (getContext() == null) return;

        Calendar now = Calendar.getInstance();
        int hour = now.get(Calendar.HOUR_OF_DAY);
        int minute = now.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(getContext(),
                (view, hourOfDay, minuteOfHour) -> {
                    Calendar target = Calendar.getInstance();
                    target.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    target.set(Calendar.MINUTE, minuteOfHour);
                    target.set(Calendar.SECOND, 0);

                    if (target.before(Calendar.getInstance())) {
                        target.add(Calendar.DATE, 1);
                    }

                    scheduleAlarmAtMillis(target.getTimeInMillis());
                    Toast.makeText(getContext(), "Alarm disetel untuk jam " + 
                            String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteOfHour), 
                            Toast.LENGTH_SHORT).show();
                }, hour, minute, true);
        timePickerDialog.show();
    }

    private void scheduleAlarmAtMillis(long triggerTime) {
        if (getContext() == null) return;

        android.app.AlarmManager alarmManager = (android.app.AlarmManager) getContext().getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(getContext(), AlarmReceiver.class);
        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getBroadcast(
                getContext(),
                0,
                intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                } else {
                    alarmManager.set(android.app.AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                    Intent permissionIntent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    startActivity(permissionIntent);
                }
            } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            } else {
                alarmManager.setExact(android.app.AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            }
        }
    }

    private void setAlarm(int minutes) {
        long triggerTime = System.currentTimeMillis() + (minutes * 60 * 1000L);
        scheduleAlarmAtMillis(triggerTime);
        Toast.makeText(getContext(), "Alarm internal disetel " + minutes + " menit lagi.", Toast.LENGTH_SHORT).show();
    }

    private void setupFeatureOpenTicket() {
        rootView.findViewById(R.id.btnOpenTicket).setOnClickListener(v -> {
            if (getActivity() != null) {
                BottomNavigationView navBar = getActivity().findViewById(R.id.bottom_navigation);
                if (navBar != null) {
                    navBar.setSelectedItemId(R.id.nav_ticket);
                }
            }
        });
    }

    private void setupFeatureSOS() {
        rootView.findViewById(R.id.btnSos).setOnClickListener(v -> {
            if (getContext() == null) return;
            // Panggilan darurat dan share lokasi via WhatsApp ke nomor yang diminta
            String phoneNumber = "081381770802";
            
            // 1. Lakukan Dial (Panggilan)
            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
            dialIntent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(dialIntent);

            // 2. Share lokasi via WhatsApp (Opsional jika user ingin lanjut kirim pesan)
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                shareLocationToNumber(phoneNumber);
            } else {
                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            }
        });
    }

    @SuppressLint("MissingPermission")
    private void shareLocationToNumber(String phoneNumber) {
        if (getActivity() == null) return;
        fusedLocationClient.getLastLocation().addOnSuccessListener(getActivity(), location -> {
            String mapsLink = "Lokasi tidak diketahui";
            if (location != null) {
                mapsLink = "https://maps.google.com/?q=" + location.getLatitude() + "," + location.getLongitude();
            }

            String message = "SOS! Saya butuh bantuan di Bus Sekolah. Lokasi saya: " + mapsLink;
            
            try {
                // Format nomor internasional untuk WhatsApp API
                String wpNumber = phoneNumber.startsWith("0") ? "62" + phoneNumber.substring(1) : phoneNumber;
                String url = "https://api.whatsapp.com/send?phone=" + wpNumber + "&text=" + java.net.URLEncoder.encode(message, "UTF-8");
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                startActivity(intent);
            } catch (Exception e) {
                // Fallback share standar
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, message);
                startActivity(Intent.createChooser(shareIntent, "Kirim SOS melalui..."));
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                shareLocationToNumber("081381770802");
            }
        }
    }
}
