
package com.example.fintrack;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fintrack.database.DatabaseHelper;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    TextView txtSaldo;
    TextView txtPemasukan;
    TextView txtPengeluaran;
    TextView txtKosong;

    Button btnTambah;

    RecyclerView recyclerTransaksi;

    DatabaseHelper databaseHelper;

    ArrayList<Transaksi> daftarTransaksi;
    TransaksiAdapter transaksiAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi database
        databaseHelper = new DatabaseHelper(this);

        // Inisialisasi komponen
        txtSaldo = findViewById(R.id.txtSaldo);
        txtPemasukan = findViewById(R.id.txtPemasukan);
        txtPengeluaran = findViewById(R.id.txtPengeluaran);
        txtKosong = findViewById(R.id.txtKosong);

        btnTambah = findViewById(R.id.btnTambah);

        recyclerTransaksi = findViewById(
                R.id.recyclerTransaksi
        );

        // Mengatur RecyclerView
        recyclerTransaksi.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerTransaksi.setNestedScrollingEnabled(false);

        // Inisialisasi daftar transaksi
        daftarTransaksi = new ArrayList<>();

        // Membuka halaman tambah transaksi
        btnTambah.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    TambahTransaksiActivity.class
            );

            startActivity(intent);
        });

        // Menampilkan data
        refreshDashboard();
    }

    // Memperbarui dashboard saat kembali ke halaman utama
    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            refreshDashboard();
        }
    }

    // Memperbarui semua komponen dashboard
    public void refreshDashboard() {
        tampilSaldo();
        tampilTransaksi();
    }

    // Menghitung saldo
    private void tampilSaldo() {

        double pemasukan = databaseHelper.totalPemasukan();
        double pengeluaran = databaseHelper.totalPengeluaran();

        double saldo = pemasukan - pengeluaran;

        txtSaldo.setText(formatRupiah(saldo));

        txtPemasukan.setText(formatRupiah(pemasukan));

        txtPengeluaran.setText(formatRupiah(pengeluaran));
    }

    // Mengambil transaksi dari SQLite dan memasukkannya ke RecyclerView
    private void tampilTransaksi() {

        daftarTransaksi.clear();

        Cursor cursor = databaseHelper.tampilTransaksi();

        if (cursor != null) {

            try {

                while (cursor.moveToNext()) {

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                    );

                    String judul = cursor.getString(
                            cursor.getColumnIndexOrThrow("judul")
                    );

                    double jumlah = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("jumlah")
                    );

                    String kategori = cursor.getString(
                            cursor.getColumnIndexOrThrow("kategori")
                    );

                    String tipe = cursor.getString(
                            cursor.getColumnIndexOrThrow("tipe")
                    );

                    String tanggal = cursor.getString(
                            cursor.getColumnIndexOrThrow("tanggal")
                    );

                    String catatan = cursor.getString(
                            cursor.getColumnIndexOrThrow("catatan")
                    );

                    Transaksi transaksi = new Transaksi(
                            id,
                            judul,
                            jumlah,
                            kategori,
                            tipe,
                            tanggal,
                            catatan
                    );

                    daftarTransaksi.add(transaksi);
                }

            } finally {
                cursor.close();
            }
        }

        // Menampilkan pesan jika transaksi kosong
        if (daftarTransaksi.isEmpty()) {

            txtKosong.setVisibility(View.VISIBLE);
            recyclerTransaksi.setVisibility(View.GONE);

        } else {

            txtKosong.setVisibility(View.GONE);
            recyclerTransaksi.setVisibility(View.VISIBLE);
        }

        // Menghubungkan data dengan adapter
        transaksiAdapter = new TransaksiAdapter(
                this,
                daftarTransaksi,
                databaseHelper
        );

        recyclerTransaksi.setAdapter(transaksiAdapter);
    }

    // Format mata uang Rupiah
    private String formatRupiah(double nominal) {

        NumberFormat format = NumberFormat.getCurrencyInstance(
                new Locale("id", "ID")
        );

        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);

        return format.format(nominal);
    }
}
