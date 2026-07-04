package id.didik.bogorschoolbus;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;

public class ProfileFragment extends Fragment {

    private TextView tvDisplayHeaderName, tvDisplayHeaderSchool;
    private TextInputEditText etName, etParentPhone, etSchool;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvDisplayHeaderName = view.findViewById(R.id.tvDisplayHeaderName);
        tvDisplayHeaderSchool = view.findViewById(R.id.tvDisplayHeaderSchool);
        etName = view.findViewById(R.id.etName);
        etParentPhone = view.findViewById(R.id.etParentPhone);
        etSchool = view.findViewById(R.id.etSchool);

        loadProfile();

        view.findViewById(R.id.btnSaveProfile).setOnClickListener(v -> saveProfile());

        view.findViewById(R.id.btnLogout).setOnClickListener(v -> {
            if (getContext() != null) {
                getContext().getSharedPreferences("BusPrefs", Context.MODE_PRIVATE)
                        .edit().clear().apply();
                Toast.makeText(getContext(), "Berhasil Logout", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(getActivity(), LoginActivity.class));
                if (getActivity() != null) getActivity().finish();
            }
        });

        return view;
    }

    private void loadProfile() {
        if (getContext() != null) {
            SharedPreferences prefs = getContext().getSharedPreferences("BusPrefs", Context.MODE_PRIVATE);
            String name = prefs.getString("nama", "");
            String phone = prefs.getString("hp_ortu", "");
            String school = prefs.getString("sekolah", "");

            // Set data ke EditText agar user bisa melihat apa yang sudah tersimpan
            etName.setText(name);
            etParentPhone.setText(phone);
            etSchool.setText(school);

            // Set data ke Header UI
            if (!name.isEmpty()) {
                tvDisplayHeaderName.setText(name);
                tvDisplayHeaderSchool.setText(school.isEmpty() ? "Siswa Bogor" : school);
            } else {
                tvDisplayHeaderName.setText("Nama Pelajar");
                tvDisplayHeaderSchool.setText("Belum diatur");
            }
        }
    }

    private void saveProfile() {
        if (getContext() != null) {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String phone = etParentPhone.getText() != null ? etParentPhone.getText().toString().trim() : "";
            String school = etSchool.getText() != null ? etSchool.getText().toString().trim() : "";

            if (name.isEmpty()) {
                etName.setError("Nama tidak boleh kosong");
                return;
            }
            
            SharedPreferences prefs = getContext().getSharedPreferences("BusPrefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("nama", name);
            editor.putString("hp_ortu", phone);
            editor.putString("sekolah", school);
            editor.apply();

            Toast.makeText(getContext(), "Profil Berhasil Disimpan!", Toast.LENGTH_SHORT).show();
            loadProfile(); // Refresh tampilan setelah simpan
        }
    }
}
