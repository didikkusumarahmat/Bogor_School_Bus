package id.didik.bogorschoolbus;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Copyright: Didik Kusuma Rahmat - 231011400020
 * MainActivity now acts as a host for Fragments and BottomNavigationView.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Request POST_NOTIFICATIONS for Alarm Feature if Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1002);
            }
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            String tag = "";
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) tag = "HOME";
            else if (itemId == R.id.nav_ticket) tag = "TICKET";
            else if (itemId == R.id.nav_history) tag = "HISTORY";
            else if (itemId == R.id.nav_routes) tag = "ROUTES";
            else if (itemId == R.id.nav_profile) tag = "PROFILE";

            Fragment selectedFragment = getSupportFragmentManager().findFragmentByTag(tag);
            
            if (selectedFragment == null) {
                if (itemId == R.id.nav_home) selectedFragment = new HomeFragment();
                else if (itemId == R.id.nav_ticket) selectedFragment = new TicketFragment();
                else if (itemId == R.id.nav_history) selectedFragment = new HistoryFragment();
                else if (itemId == R.id.nav_routes) selectedFragment = new RoutesFragment();
                else if (itemId == R.id.nav_profile) selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment, tag)
                        .commit();
            }
            return true;
        });

        // Load Default Fragment
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }
}