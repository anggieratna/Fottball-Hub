package com.example.fottballhub;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class JadwalActivity extends AppCompatActivity {

    CalendarView calendarView;
    Button btnTambahJadwal;
    LinearLayout containerDaftarJadwal;

    Calendar tanggalDipilih = Calendar.getInstance();

    SharedPreferences preferences;
    JSONArray daftarJadwal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_jadwal);

        calendarView = findViewById(R.id.calendarView);
        btnTambahJadwal = findViewById(R.id.btnTambahJadwal);
        containerDaftarJadwal = findViewById(R.id.containerDaftarJadwal);

        preferences = getSharedPreferences("DataJadwal", MODE_PRIVATE);

        // Ambil jadwal yang sebelumnya sudah disimpan
        muatJadwal();

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            tanggalDipilih.set(year, month, dayOfMonth);
        });

        btnTambahJadwal.setOnClickListener(v -> tampilkanFormJadwal());
    }

    private void tampilkanFormJadwal() {
        EditText inputNama = new EditText(this);
        inputNama.setHint("Contoh: Latihan rutin tim");

        new AlertDialog.Builder(this)
                .setTitle("Tambah Jadwal")
                .setMessage("Masukkan nama kegiatan:")
                .setView(inputNama)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Lanjut", (dialog, which) -> {
                    String nama = inputNama.getText().toString().trim();

                    if (nama.isEmpty()) {
                        Toast.makeText(this,
                                "Nama kegiatan harus diisi",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    pilihWaktu(nama);
                })
                .show();
    }

    private void pilihWaktu(String nama) {
        int jam = 15;
        int menit = 30;

        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            tambahJadwal(nama, hourOfDay, minute);
        }, jam, menit, true).show();
    }

    private void tambahJadwal(String nama, int jam, int menit) {
        SimpleDateFormat formatTanggal =
                new SimpleDateFormat("dd MMMM yyyy", new Locale("id", "ID"));

        String tanggal = formatTanggal.format(tanggalDipilih.getTime());
        String waktu = String.format(
                Locale.getDefault(),
                "%02d:%02d WIB",
                jam,
                menit
        );

        // Buat data jadwal baru
        JSONObject jadwalBaru = new JSONObject();

        try {
            jadwalBaru.put("nama", nama);
            jadwalBaru.put("tanggal", tanggal);
            jadwalBaru.put("waktu", waktu);

            // Tambahkan ke daftar yang tersimpan
            daftarJadwal.put(jadwalBaru);

            // Simpan daftar jadwal ke HP
            preferences.edit()
                    .putString("daftar_jadwal", daftarJadwal.toString())
                    .apply();

            // Tampilkan jadwal di layar
            tampilkanJadwal(nama, tanggal, waktu);

            Toast.makeText(this,
                    "Jadwal berhasil disimpan",
                    Toast.LENGTH_SHORT).show();

        } catch (JSONException e) {
            Toast.makeText(this,
                    "Jadwal gagal disimpan",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void muatJadwal() {
        String dataTersimpan = preferences.getString("daftar_jadwal", "[]");

        try {
            daftarJadwal = new JSONArray(dataTersimpan);

            // Tampilkan kembali semua jadwal yang tersimpan
            for (int i = 0; i < daftarJadwal.length(); i++) {
                JSONObject jadwal = daftarJadwal.getJSONObject(i);

                String nama = jadwal.getString("nama");
                String tanggal = jadwal.getString("tanggal");
                String waktu = jadwal.getString("waktu");

                tampilkanJadwal(nama, tanggal, waktu);
            }

        } catch (JSONException e) {
            daftarJadwal = new JSONArray();
        }
    }

    private void tampilkanJadwal(String nama, String tanggal, String waktu) {
        TextView itemJadwal = new TextView(this);

        itemJadwal.setText(
                nama + "\n" +
                        tanggal + "\n" +
                        waktu + "\n" +
                        "Lapangan Excavator FC"
        );

        itemJadwal.setTextSize(14);
        itemJadwal.setTextColor(Color.BLACK);
        itemJadwal.setTypeface(null, Typeface.BOLD);
        itemJadwal.setPadding(24, 20, 24, 20);
        itemJadwal.setBackgroundResource(R.drawable.bg_menu_card);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        params.setMargins(0, 8, 0, 8);
        itemJadwal.setLayoutParams(params);

        containerDaftarJadwal.addView(itemJadwal);
    }
}