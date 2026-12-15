package com.example.fottballhub;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TambahPemainActivity extends AppCompatActivity {

    EditText edtNamaPemain, edtNomorPunggung, edtPosisiPemain;
    Button btnSimpanPemain;
    TextView btnKembaliTambah;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_pemain);

        // Menghubungkan komponen XML
        edtNamaPemain = findViewById(R.id.edtNamaPemain);
        edtNomorPunggung = findViewById(R.id.edtNomorPunggung);
        edtPosisiPemain = findViewById(R.id.edtPosisiPemain);
        btnSimpanPemain = findViewById(R.id.btnSimpanPemain);
        btnKembaliTambah = findViewById(R.id.btnKembaliTambah);

        // Membuat koneksi database
        databaseHelper = new DatabaseHelper(this);

        // Tombol kembali
        btnKembaliTambah.setOnClickListener(v -> {
            finish();
        });

        // Tombol simpan
        btnSimpanPemain.setOnClickListener(v -> {

            String nama = edtNamaPemain.getText().toString().trim();
            String nomor = edtNomorPunggung.getText().toString().trim();
            String posisi = edtPosisiPemain.getText().toString().trim();

            if (nama.isEmpty()) {
                edtNamaPemain.setError("Nama harus diisi");
                edtNamaPemain.requestFocus();
                return;
            }

            if (nomor.isEmpty()) {
                edtNomorPunggung.setError("Nomor punggung harus diisi");
                edtNomorPunggung.requestFocus();
                return;
            }

            if (posisi.isEmpty()) {
                edtPosisiPemain.setError("Posisi harus diisi");
                edtPosisiPemain.requestFocus();
                return;
            }

            boolean berhasil = databaseHelper.tambahPemain(
                    nama,
                    nomor,
                    posisi
            );

            if (berhasil) {

                Toast.makeText(
                        this,
                        "Pemain berhasil ditambahkan",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            } else {

                Toast.makeText(
                        this,
                        "Gagal menyimpan pemain",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}
