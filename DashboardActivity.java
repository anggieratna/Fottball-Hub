package com.example.fottballhub;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    LinearLayout menuPemain, menuJadwal, menuAbsensi, menuProfil;
    LinearLayout navBeranda, navPemain, navJadwal, navAbsensi, navProfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Menu utama
        menuPemain = findViewById(R.id.menuPemain);
        menuJadwal = findViewById(R.id.menuJadwal);
        menuAbsensi = findViewById(R.id.menuAbsensi);
        menuProfil = findViewById(R.id.menuProfil);

        // Navigasi bawah
        navBeranda = findViewById(R.id.navBeranda);
        navPemain = findViewById(R.id.navPemain);
        navJadwal = findViewById(R.id.navJadwal);
        navAbsensi = findViewById(R.id.navAbsensi);
        navProfil = findViewById(R.id.navProfil);

        // Klik menu utama
        menuPemain.setOnClickListener(v ->
                bukaHalaman(DataPemainActivity.class));

        menuJadwal.setOnClickListener(v ->
                bukaHalaman(JadwalActivity.class));

        menuAbsensi.setOnClickListener(v ->
                bukaHalaman(AbsensiActivity.class));

        menuProfil.setOnClickListener(v ->
                bukaHalaman(ProfilActivity.class));

        // Klik navigasi bawah
        navBeranda.setOnClickListener(v -> {
            // Sudah berada di halaman Dashboard
        });

        navPemain.setOnClickListener(v ->
                bukaHalaman(DataPemainActivity.class));

        navJadwal.setOnClickListener(v ->
                bukaHalaman(JadwalActivity.class));

        navAbsensi.setOnClickListener(v ->
                bukaHalaman(AbsensiActivity.class));

        navProfil.setOnClickListener(v ->
                bukaHalaman(ProfilActivity.class));
    }

    private void bukaHalaman(Class<?> halaman) {
        Intent intent = new Intent(DashboardActivity.this, halaman);
        startActivity(intent);
    }
}