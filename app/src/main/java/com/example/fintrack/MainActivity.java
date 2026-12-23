package com.example.fintrack;

import android.annotation.SuppressLint;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fintrack.database.DatabaseHelper;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    TextView txtSaldo;
    TextView txtPemasukan;
    TextView txtPengeluaran;
    Button btnTambah;
    DatabaseHelper databaseHelper;
    LinearLayout containerTransaksi;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        databaseHelper = new DatabaseHelper(this);
//        try {
//
//            databaseHelper.getReadableDatabase();
//
//            Toast.makeText(
//                    this,
//                    "Database FinTrack berhasil terhubung!",
//                    Toast.LENGTH_LONG
//            ).show();
//
//        } catch (Exception e) {
//
//            Toast.makeText(
//                    this,
//                    "Database gagal: " + e.getMessage(),
//                    Toast.LENGTH_LONG
//            ).show();
//
//        }

        // Menghubungkan komponen XML
        txtSaldo = findViewById(R.id.txtSaldo);
        txtPemasukan = findViewById(R.id.txtPemasukan);
        txtPengeluaran = findViewById(R.id.txtPengeluaran);
        btnTambah = findViewById(R.id.btnTambah);
        containerTransaksi = findViewById(R.id.containerTransaksi);

//        // Data sementara
//        txtSaldo.setText("Rp 1.500.000");
//        txtPemasukan.setText("Rp 2.000.000");
//        txtPengeluaran.setText("Rp 500.000");

        //Tombol tambah transaksi
        btnTambah.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    TambahTransaksiActivity.class
            );

            startActivity(intent);

        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        tampilSaldo();
        tampilTransaksi();
    }

    @SuppressLint("SetTextI18n")
    private void tampilTransaksi() {
        containerTransaksi.removeAllViews();
        Cursor cursor = databaseHelper.tampilTransaksi();
        if (cursor.getCount() == 0) {

            TextView kosong = new TextView(this);
            kosong.setText("Belum ada transaksi");
            kosong.setTextSize(14);
            kosong.setTextColor(Color.GRAY);
            kosong.setPadding(10, 25, 10, 25);

            containerTransaksi.addView(kosong);

        } else {

            while (cursor.moveToNext()) {
                String judul =
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("judul")
                        );
                double jumlah =
                        cursor.getDouble(
                                cursor.getColumnIndexOrThrow("jumlah")
                        );
                String tipe =
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("tipe")
                        );

                LinearLayout item = new LinearLayout(this);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setPadding(15, 15, 15, 15);
                item.setBackgroundColor(
                        Color.WHITE
                );

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );
                params.bottomMargin = 12;
                item.setLayoutParams(params);
                TextView nama = new TextView(this);
                nama.setText(judul);
                nama.setTextSize(16);
                nama.setTextColor(Color.BLACK);
                TextView nominal = new TextView(this);
                nominal.setText(
                        (tipe.equals("Pemasukan") ? "+ " : "- ")
                                + formatRupiah(jumlah)
                );
                nominal.setTextSize(14);
                nominal.setTextColor(
                        tipe.equals("Pemasukan")
                                ? Color.rgb(22, 163, 74)
                                : Color.rgb(220, 38, 38)
                );
                item.addView(nama);
                item.addView(nominal);

                containerTransaksi.addView(item);

            }
        }
    }
    private void tampilSaldo() {
        double pemasukan = databaseHelper.totalPemasukan();
        double pengeluaran = databaseHelper.totalPengeluaran();
        double saldo = pemasukan - pengeluaran;
        txtSaldo.setText(formatRupiah(saldo));
        txtPemasukan.setText(formatRupiah(pemasukan));
        txtPengeluaran.setText(formatRupiah(pengeluaran));
    }
    private String formatRupiah(double jumlah) {
        NumberFormat format =
                NumberFormat.getCurrencyInstance(
                        new Locale("id", "ID")
                );
        format.setMaximumFractionDigits(0);

        return format.format(jumlah);
    }
}
