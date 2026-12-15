package com.example.fottballhub;

import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class DataPemainActivity extends AppCompatActivity {

    EditText edtCariPemain;
    LinearLayout containerPemain;
    TextView btnTambahPemain;
    ImageView btnCariPemain;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_pemain);

        edtCariPemain = findViewById(R.id.edtCariPemain);
        containerPemain = findViewById(R.id.containerPemain);
        btnTambahPemain = findViewById(R.id.btnTambahPemain);
        btnCariPemain = findViewById(R.id.btnCariPemain);

        databaseHelper = new DatabaseHelper(this);

        btnTambahPemain.setOnClickListener(v -> {
            startActivity(new android.content.Intent(
                    DataPemainActivity.this,
                    TambahPemainActivity.class
            ));
        });

        btnCariPemain.setOnClickListener(v ->
                edtCariPemain.requestFocus()
        );

        edtCariPemain.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                cariPemain(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        muatDataPemain();
    }

    private void muatDataPemain() {
        containerPemain.removeAllViews();

        Cursor cursor = databaseHelper.tampilkanPemain();

        if (cursor.getCount() == 0) {
            TextView kosong = new TextView(this);
            kosong.setText(
                    "Belum ada data pemain.\nTekan tombol + untuk menambahkan pemain."
            );
            kosong.setTextColor(Color.GRAY);
            kosong.setTextSize(14);
            kosong.setGravity(Gravity.CENTER);
            kosong.setPadding(16, 30, 16, 30);

            containerPemain.addView(kosong);
            cursor.close();
            return;
        }

        while (cursor.moveToNext()) {
            int id = cursor.getInt(
                    cursor.getColumnIndexOrThrow("id")
            );

            String nama = cursor.getString(
                    cursor.getColumnIndexOrThrow("nama")
            );

            String nomor = cursor.getString(
                    cursor.getColumnIndexOrThrow("nomor_punggung")
            );

            String posisi = cursor.getString(
                    cursor.getColumnIndexOrThrow("posisi")
            );

            buatBarisPemain(id, nama, nomor, posisi);
        }

        cursor.close();
        cariPemain(edtCariPemain.getText().toString());
    }

    private void buatBarisPemain(
            int id, String nama, String nomor, String posisi) {

        CardView kartu = new CardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 12);
        kartu.setLayoutParams(cardParams);
        kartu.setRadius(16);
        kartu.setCardElevation(2);
        kartu.setCardBackgroundColor(Color.WHITE);

        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        baris.setPadding(14, 14, 14, 14);

        ImageView foto = new ImageView(this);
        foto.setImageResource(R.drawable.icon_pemain);

        LinearLayout.LayoutParams fotoParams =
                new LinearLayout.LayoutParams(48, 48);

        foto.setLayoutParams(fotoParams);
        foto.setScaleType(ImageView.ScaleType.FIT_CENTER);

        LinearLayout informasi = new LinearLayout(this);
        informasi.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams infoParams =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                );

        infoParams.setMargins(12, 0, 8, 0);
        informasi.setLayoutParams(infoParams);

        TextView teksNama = new TextView(this);
        teksNama.setText(nama);
        teksNama.setTextColor(Color.rgb(35, 35, 35));
        teksNama.setTextSize(15);
        teksNama.setTypeface(null, Typeface.BOLD);

        TextView teksDetail = new TextView(this);
        teksDetail.setText("#" + nomor + "  •  " + posisi);
        teksDetail.setTextColor(Color.GRAY);
        teksDetail.setTextSize(12);

        informasi.addView(teksNama);
        informasi.addView(teksDetail);

        TextView panah = new TextView(this);
        panah.setText("›");
        panah.setTextColor(Color.rgb(143, 23, 36));
        panah.setTextSize(28);

        baris.addView(foto);
        baris.addView(informasi);
        baris.addView(panah);

        kartu.addView(baris);
        kartu.setTag(nama);

        // Tekan kartu untuk mengedit pemain
        kartu.setOnClickListener(v ->
                dialogEditPemain(id, nama, nomor, posisi)
        );

        // Tekan lama kartu untuk menghapus pemain
        kartu.setOnLongClickListener(v -> {
            konfirmasiHapus(id, nama);
            return true;
        });

        containerPemain.addView(kartu);
    }

    private void dialogEditPemain(
            int id, String nama, String nomor, String posisi) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 8, 24, 0);

        EditText inputNama = new EditText(this);
        inputNama.setHint("Nama pemain");
        inputNama.setSingleLine(true);
        inputNama.setText(nama);

        EditText inputNomor = new EditText(this);
        inputNomor.setHint("Nomor punggung");
        inputNomor.setSingleLine(true);
        inputNomor.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );
        inputNomor.setText(nomor);

        EditText inputPosisi = new EditText(this);
        inputPosisi.setHint("Posisi pemain");
        inputPosisi.setSingleLine(true);
        inputPosisi.setText(posisi);

        layout.addView(inputNama);
        layout.addView(inputNomor);
        layout.addView(inputPosisi);

        new AlertDialog.Builder(this)
                .setTitle("Edit Data Pemain")
                .setView(layout)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", (dialog, which) -> {

                    String namaBaru =
                            inputNama.getText().toString().trim();

                    String nomorBaru =
                            inputNomor.getText().toString().trim();

                    String posisiBaru =
                            inputPosisi.getText().toString().trim();

                    if (namaBaru.isEmpty()
                            || nomorBaru.isEmpty()
                            || posisiBaru.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Semua data harus diisi",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    boolean berhasil = databaseHelper.editPemain(
                            id, namaBaru, nomorBaru, posisiBaru
                    );

                    if (berhasil) {
                        Toast.makeText(
                                this,
                                "Data pemain berhasil diperbarui",
                                Toast.LENGTH_SHORT
                        ).show();

                        muatDataPemain();
                    } else {
                        Toast.makeText(
                                this,
                                "Gagal memperbarui data",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .show();
    }

    private void konfirmasiHapus(int id, String nama) {

        new AlertDialog.Builder(this)
                .setTitle("Hapus Pemain")
                .setMessage(
                        "Apakah kamu yakin ingin menghapus data " +
                                nama + "?"
                )
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (dialog, which) -> {

                    boolean berhasil =
                            databaseHelper.hapusPemain(id);

                    if (berhasil) {
                        Toast.makeText(
                                this,
                                "Pemain berhasil dihapus",
                                Toast.LENGTH_SHORT
                        ).show();

                        muatDataPemain();
                    } else {
                        Toast.makeText(
                                this,
                                "Gagal menghapus pemain",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .show();
    }

    private void cariPemain(String kataKunci) {

        String keyword = kataKunci.toLowerCase().trim();

        for (int i = 0;
             i < containerPemain.getChildCount();
             i++) {

            View item = containerPemain.getChildAt(i);
            Object tag = item.getTag();

            if (tag == null) {
                item.setVisibility(View.VISIBLE);
                continue;
            }

            String nama = tag.toString().toLowerCase();

            item.setVisibility(
                    nama.contains(keyword)
                            ? View.VISIBLE
                            : View.GONE
            );
        }
    }
}
