
package com.example.fintrack;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.fintrack.database.DatabaseHelper;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    TextView txtSaldo, txtPemasukan, txtPengeluaran, txtKosong;

    LinearLayout containerTransaksi;

    Button btnTambah;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        // Inisialisasi komponen
        txtSaldo = findViewById(R.id.txtSaldo);
        txtPemasukan = findViewById(R.id.txtPemasukan);
        txtPengeluaran = findViewById(R.id.txtPengeluaran);
        txtKosong = findViewById(R.id.txtKosong);

        containerTransaksi = findViewById(R.id.containerTransaksi);

        btnTambah = findViewById(R.id.btnTambah);

        // Tombol tambah transaksi
        btnTambah.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    TambahTransaksiActivity.class
            );

            startActivity(intent);
        });

        tampilSaldo();
        tampilTransaksi();
    }

    // Memperbarui dashboard ketika kembali dari halaman lain
    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            tampilSaldo();
            tampilTransaksi();
        }
    }

    // Menghitung saldo dan total transaksi
    private void tampilSaldo() {

        double pemasukan = databaseHelper.totalPemasukan();
        double pengeluaran = databaseHelper.totalPengeluaran();
        double saldo = pemasukan - pengeluaran;

        txtSaldo.setText(formatRupiah(saldo));
        txtPemasukan.setText(formatRupiah(pemasukan));
        txtPengeluaran.setText(formatRupiah(pengeluaran));
    }

    // Menampilkan seluruh transaksi
    private void tampilTransaksi() {

        containerTransaksi.removeAllViews();

        Cursor cursor = databaseHelper.tampilTransaksi();

        if (cursor == null) {
            txtKosong.setVisibility(View.VISIBLE);
            return;
        }

        if (cursor.getCount() == 0) {
            txtKosong.setVisibility(View.VISIBLE);
            cursor.close();
            return;
        }

        txtKosong.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);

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

            // Membuat item transaksi
            View item = inflater.inflate(
                    R.layout.item_transaksi,
                    containerTransaksi,
                    false
            );

            TextView txtJudul = item.findViewById(
                    R.id.txtJudulTransaksi
            );

            TextView txtKategori = item.findViewById(
                    R.id.txtKategoriTransaksi
            );

            TextView txtTanggal = item.findViewById(
                    R.id.txtTanggalTransaksi
            );

            TextView txtJumlah = item.findViewById(
                    R.id.txtJumlahTransaksi
            );

            Button btnEdit = item.findViewById(
                    R.id.btnEditTransaksi
            );

            Button btnHapus = item.findViewById(
                    R.id.btnHapusTransaksi
            );

            // Mengisi data transaksi
            txtJudul.setText(judul);
            txtKategori.setText(kategori);
            txtTanggal.setText(tanggal);

            boolean pemasukan = tipe != null
                    && tipe.trim().equalsIgnoreCase("Pemasukan");

            if (pemasukan) {
                txtJumlah.setText("+ " + formatRupiah(jumlah));
                txtJumlah.setTextColor(
                        getResources().getColor(R.color.income)
                );
            } else {
                txtJumlah.setText("- " + formatRupiah(jumlah));
                txtJumlah.setTextColor(
                        getResources().getColor(R.color.expense)
                );
            }

            // Tombol edit transaksi
            btnEdit.setOnClickListener(v -> {

                Intent intent = new Intent(
                        MainActivity.this,
                        EditTransaksiActivity.class
                );

                intent.putExtra("id", id);

                startActivity(intent);
            });

            // Tombol hapus transaksi
            btnHapus.setOnClickListener(v -> {

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Hapus Transaksi")
                        .setMessage(
                                "Apakah kamu yakin ingin menghapus transaksi ini?"
                        )
                        .setPositiveButton("Hapus", (dialog, which) -> {

                            boolean berhasil =
                                    databaseHelper.hapusTransaksi(id);

                            if (berhasil) {

                                Toast.makeText(
                                        MainActivity.this,
                                        "Transaksi berhasil dihapus",
                                        Toast.LENGTH_SHORT
                                ).show();

                                tampilSaldo();
                                tampilTransaksi();

                            } else {

                                Toast.makeText(
                                        MainActivity.this,
                                        "Gagal menghapus transaksi",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        })
                        .setNegativeButton("Batal", null)
                        .show();
            });

            containerTransaksi.addView(item);
        }

        cursor.close();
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
