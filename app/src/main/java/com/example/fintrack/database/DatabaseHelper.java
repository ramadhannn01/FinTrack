
package com.example.fintrack.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "fintrack.db";
    private static final int DATABASE_VERSION = 1;
    public static final String TABLE_TRANSAKSI = "transaksi";
    private final Context context;
    public DatabaseHelper(Context context) {

        super(context, DATABASE_NAME, null, DATABASE_VERSION);

        this.context = context;

        salinDatabase();
    }

    // Menyalin database dari assets
    private void salinDatabase() {

        File databaseFile = context.getDatabasePath(DATABASE_NAME);

        if (databaseFile.exists()) {
            return;
        }

        File folder = databaseFile.getParentFile();

        if (folder != null && !folder.exists()) {
            folder.mkdirs();
        }

        try (
                InputStream input =
                        context.getAssets().open(DATABASE_NAME);

                FileOutputStream output =
                        new FileOutputStream(databaseFile)
        ) {

            byte[] buffer = new byte[1024];

            int length;

            while ((length = input.read(buffer)) > 0) {
                output.write(buffer, 0, length);
            }

            output.flush();

        } catch (IOException e) {

            throw new RuntimeException(
                    "Gagal menyalin database: " + e.getMessage()
            );

        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Digunakan sebagai cadangan jika database
        // belum tersedia dari folder assets.

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS transaksi (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "judul TEXT NOT NULL," +
                        "jumlah REAL NOT NULL," +
                        "kategori TEXT NOT NULL," +
                        "tipe TEXT NOT NULL," +
                        "tanggal TEXT NOT NULL," +
                        "catatan TEXT)"
        );

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS kategori (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "nama_kategori TEXT NOT NULL," +
                        "tipe TEXT NOT NULL)"
        );
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {
        // Jangan menghapus tabel agar data tidak hilang.
        // Migrasi database dapat ditambahkan di sini.
    }

    // Menambahkan transaksi
    public boolean tambahTransaksi(
            String judul,
            double jumlah,
            String kategori,
            String tipe,
            String tanggal,
            String catatan
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("judul", judul);
        values.put("jumlah", jumlah);
        values.put("kategori", kategori);
        values.put("tipe", tipe);
        values.put("tanggal", tanggal);
        values.put("catatan", catatan);

        long result = db.insert(
                TABLE_TRANSAKSI,
                null,
                values
        );

        return result != -1;
    }

    // Menampilkan transaksi
    public Cursor tampilTransaksi() {

        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM transaksi ORDER BY id DESC",
                null
        );
    }
    //method editv transaksi
    public boolean editTransaksi(
            int id,
            String judul,
            double jumlah,
            String kategori,
            String tipe,
            String tanggal,
            String catatan) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("judul", judul);
        values.put("jumlah", jumlah);
        values.put("kategori", kategori);
        values.put("tipe", tipe);
        values.put("tanggal", tanggal);
        values.put("catatan", catatan);

        int hasil = db.update(
                "transaksi",
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return hasil > 0;
    }
    // method hapus transaksi
    public boolean hapusTransaksi(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int hasil = db.delete(
                "transaksi",
                "id = ?",
                new String[]{String.valueOf(id)}
        );
        return hasil > 0;
    }

    // Total pemasukan
    public double totalPemasukan() {

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(jumlah) FROM transaksi WHERE tipe = ?",
                new String[]{"Pemasukan"}
        );
        double total = 0;
        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // Total pengeluaran
    public double totalPengeluaran() {

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(jumlah) FROM transaksi WHERE tipe = ?",
                new String[]{"Pengeluaran"}
        );
        double total = 0;
        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // Total saldo
    public double totalSaldo() {
        return totalPemasukan() - totalPengeluaran();
    }
}
