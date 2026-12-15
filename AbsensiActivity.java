package com.example.fottballhub;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AbsensiActivity extends AppCompatActivity {

    LinearLayout cardDaftarAbsensi;
    Button btnSimpanAbsensi;
    TextView btnKembaliAbsensi;
    TextView txtTanggalAbsensi;

    DatabaseHelper databaseHelper;

    Calendar tanggalDipilih = Calendar.getInstance();

    String tanggalTerpilih;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_absensi);

        cardDaftarAbsensi = findViewById(R.id.cardDaftarAbsensi);
        btnSimpanAbsensi = findViewById(R.id.btnSimpanAbsensi);
        btnKembaliAbsensi = findViewById(R.id.btnKembaliAbsensi);
        txtTanggalAbsensi = findViewById(R.id.txtTanggalAbsensi);

        databaseHelper = new DatabaseHelper(this);

        // Mengatur tanggal awal
        perbaruiTanggal();

        // Tombol kembali
        btnKembaliAbsensi.setOnClickListener(v -> finish());

        // Memilih tanggal latihan
        txtTanggalAbsensi.setOnClickListener(v -> pilihTanggal());

        // Menampilkan daftar pemain
        tampilkanDaftarPemain();

        // Tombol simpan
        btnSimpanAbsensi.setOnClickListener(v -> simpanSemuaAbsensi());
    }

    // FORMAT TANGGAL
    private void perbaruiTanggal() {

        SimpleDateFormat formatDatabase =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        tanggalTerpilih = formatDatabase.format(
                tanggalDipilih.getTime()
        );

        SimpleDateFormat formatTampilan =
                new SimpleDateFormat(
                        "EEEE, dd MMMM yyyy",
                        new Locale("id", "ID")
                );

        txtTanggalAbsensi.setText(
                formatTampilan.format(tanggalDipilih.getTime())
        );
    }

    // MEMILIH TANGGAL LATIHAN
    private void pilihTanggal() {

        DatePickerDialog datePickerDialog =
                new DatePickerDialog(
                        this,
                        (view, year, month, dayOfMonth) -> {

                            tanggalDipilih.set(
                                    year,
                                    month,
                                    dayOfMonth
                            );

                            perbaruiTanggal();

                            // Memuat absensi sesuai tanggal pilihan
                            tampilkanDaftarPemain();
                        },
                        tanggalDipilih.get(Calendar.YEAR),
                        tanggalDipilih.get(Calendar.MONTH),
                        tanggalDipilih.get(Calendar.DAY_OF_MONTH)
                );

        datePickerDialog.show();
    }

    // MENAMPILKAN DAFTAR PEMAIN DAN ABSENSI
    private void tampilkanDaftarPemain() {

        cardDaftarAbsensi.removeAllViews();

        Cursor cursor = databaseHelper.tampilkanAbsensi(
                tanggalTerpilih
        );

        try {

            if (cursor.getCount() == 0) {

                TextView kosong = new TextView(this);

                kosong.setText(
                        "Belum ada pemain. Tambahkan pemain terlebih dahulu."
                );

                kosong.setTextSize(14);
                kosong.setTextColor(0xFF777777);
                kosong.setGravity(Gravity.CENTER);
                kosong.setPadding(16, 30, 16, 30);

                cardDaftarAbsensi.addView(kosong);

                return;
            }

            int idIndex = cursor.getColumnIndexOrThrow("id");
            int namaIndex = cursor.getColumnIndexOrThrow("nama");
            int statusIndex = cursor.getColumnIndexOrThrow("status");

            while (cursor.moveToNext()) {

                int id = cursor.getInt(idIndex);

                String nama = cursor.getString(namaIndex);

                String status = cursor.isNull(statusIndex)
                        ? ""
                        : cursor.getString(statusIndex);

                buatBarisAbsensi(id, nama, status);
            }

        } finally {
            cursor.close();
        }
    }

    // MEMBUAT BARIS ABSENSI
    private void buatBarisAbsensi(
            int pemainId,
            String nama,
            String statusTersimpan
    ) {

        LinearLayout baris = new LinearLayout(this);

        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        baris.setPadding(12, 12, 12, 12);

        LinearLayout.LayoutParams barisParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        barisParams.setMargins(0, 0, 0, 8);

        baris.setLayoutParams(barisParams);
        baris.setBackgroundResource(R.drawable.bg_menu_card);

        TextView teksNama = new TextView(this);

        teksNama.setText(nama);
        teksNama.setTextSize(14);
        teksNama.setTextColor(0xFF222222);

        teksNama.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        LinearLayout.LayoutParams namaParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        teksNama.setLayoutParams(namaParams);

        Spinner pilihanStatus = new Spinner(this);

        String[] daftarStatus = {
                "Pilih Status",
                "Hadir",
                "Izin",
                "Alfa"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                daftarStatus
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        pilihanStatus.setAdapter(adapter);
        pilihanStatus.setTag(pemainId);

        // Menampilkan status yang sudah tersimpan
        if (statusTersimpan != null && !statusTersimpan.isEmpty()) {

            for (int i = 1; i < daftarStatus.length; i++) {

                if (daftarStatus[i].equalsIgnoreCase(statusTersimpan)) {

                    pilihanStatus.setSelection(i);
                    break;
                }
            }
        }

        baris.addView(teksNama);
        baris.addView(pilihanStatus);

        cardDaftarAbsensi.addView(baris);
    }

    // MENYIMPAN SEMUA ABSENSI
    private void simpanSemuaAbsensi() {

        int jumlahBerhasil = 0;
        int jumlahGagal = 0;
        int belumDipilih = 0;

        for (int i = 0; i < cardDaftarAbsensi.getChildCount(); i++) {

            View item = cardDaftarAbsensi.getChildAt(i);

            if (!(item instanceof LinearLayout)) {
                continue;
            }

            LinearLayout baris = (LinearLayout) item;

            if (baris.getChildCount() < 2 ||
                    !(baris.getChildAt(1) instanceof Spinner)) {
                continue;
            }

            Spinner pilihanStatus =
                    (Spinner) baris.getChildAt(1);

            int pemainId = (int) pilihanStatus.getTag();

            String status =
                    pilihanStatus.getSelectedItem().toString();

            // Jangan menyimpan jika status belum dipilih
            if (pilihanStatus.getSelectedItemPosition() == 0) {
                belumDipilih++;
                continue;
            }

            boolean berhasil = databaseHelper.simpanAbsensi(
                    pemainId,
                    tanggalTerpilih,
                    status
            );

            if (berhasil) {
                jumlahBerhasil++;
            } else {
                jumlahGagal++;
            }
        }

        if (jumlahBerhasil > 0) {

            String pesan = jumlahBerhasil +
                    " absensi berhasil disimpan";

            if (jumlahGagal > 0 || belumDipilih > 0) {
                pesan += ". Gagal: " + jumlahGagal +
                        ", belum dipilih: " + belumDipilih;
            }

            Toast.makeText(
                    this,
                    pesan,
                    Toast.LENGTH_LONG
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Belum ada absensi yang berhasil disimpan",
                    Toast.LENGTH_LONG
            ).show();
        }

        // Muat kembali status dari database
        tampilkanDaftarPemain();
    }
}
