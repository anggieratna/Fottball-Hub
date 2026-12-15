package com.example.fottballhub;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "FootballHub.db";
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // TABEL PEMAIN
        db.execSQL(
                "CREATE TABLE pemain (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nama TEXT NOT NULL, " +
                        "nomor_punggung TEXT, " +
                        "posisi TEXT)"
        );

        // TABEL ABSENSI
        db.execSQL(
                "CREATE TABLE absensi (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "pemain_id INTEGER, " +
                        "tanggal TEXT, " +
                        "status TEXT, " +
                        "FOREIGN KEY(pemain_id) REFERENCES pemain(id))"
        );

        // TABEL JADWAL
        buatTabelJadwal(db);
    }

    private void buatTabelJadwal(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS jadwal (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "tanggal TEXT NOT NULL, " +
                        "waktu TEXT NOT NULL, " +
                        "lokasi TEXT, " +
                        "keterangan TEXT)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            buatTabelJadwal(db);
        }
    }

    // =================================
    // DATA PEMAIN
    // =================================

    public boolean tambahPemain(String nama, String nomor, String posisi) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nama", nama);
        values.put("nomor_punggung", nomor);
        values.put("posisi", posisi);

        return db.insert("pemain", null, values) != -1;
    }

    public Cursor tampilkanPemain() {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM pemain ORDER BY nama ASC",
                null
        );
    }

    public boolean editPemain(int id, String nama, String nomor, String posisi) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nama", nama);
        values.put("nomor_punggung", nomor);
        values.put("posisi", posisi);

        return db.update(
                "pemain",
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    public boolean hapusPemain(int id) {
        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();

        try {
            // Hapus absensi milik pemain terlebih dahulu
            db.delete(
                    "absensi",
                    "pemain_id=?",
                    new String[]{String.valueOf(id)}
            );

            // Kemudian hapus data pemain
            int hasil = db.delete(
                    "pemain",
                    "id=?",
                    new String[]{String.valueOf(id)}
            );

            db.setTransactionSuccessful();

            return hasil > 0;

        } finally {
            db.endTransaction();
        }
    }

    // =================================
    // DATA ABSENSI
    // =================================

    public boolean simpanAbsensi(int pemainId, String tanggal, String status) {
        SQLiteDatabase db = getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM absensi WHERE pemain_id=? AND tanggal=?",
                new String[]{
                        String.valueOf(pemainId),
                        tanggal
                }
        );

        try {
            if (cursor.moveToFirst()) {

                int idAbsensi = cursor.getInt(0);

                ContentValues values = new ContentValues();
                values.put("status", status);

                return db.update(
                        "absensi",
                        values,
                        "id=?",
                        new String[]{String.valueOf(idAbsensi)}
                ) > 0;

            } else {

                ContentValues values = new ContentValues();
                values.put("pemain_id", pemainId);
                values.put("tanggal", tanggal);
                values.put("status", status);

                return db.insert("absensi", null, values) != -1;
            }

        } finally {
            cursor.close();
        }
    }

    public Cursor tampilkanAbsensi(String tanggal) {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT pemain.id, pemain.nama, absensi.status " +
                        "FROM pemain " +
                        "LEFT JOIN absensi ON pemain.id = absensi.pemain_id " +
                        "AND absensi.tanggal = ? " +
                        "ORDER BY pemain.nama ASC",
                new String[]{tanggal}
        );
    }

    // =================================
    // DATA JADWAL
    // =================================

    public boolean tambahJadwal(
            String tanggal,
            String waktu,
            String lokasi,
            String keterangan
    ) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("tanggal", tanggal);
        values.put("waktu", waktu);
        values.put("lokasi", lokasi);
        values.put("keterangan", keterangan);

        return db.insert("jadwal", null, values) != -1;
    }

    public Cursor tampilkanJadwal(String tanggal) {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM jadwal WHERE tanggal=? ORDER BY waktu ASC",
                new String[]{tanggal}
        );
    }

    public boolean editJadwal(
            int id,
            String tanggal,
            String waktu,
            String lokasi,
            String keterangan
    ) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("tanggal", tanggal);
        values.put("waktu", waktu);
        values.put("lokasi", lokasi);
        values.put("keterangan", keterangan);

        return db.update(
                "jadwal",
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    public boolean hapusJadwal(int id) {
        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                "jadwal",
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }
}
