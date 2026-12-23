package com.example.fintrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.content.Intent;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fintrack.database.DatabaseHelper;

public class MainActivity extends AppCompatActivity {
    TextView txtSaldo;
    TextView txtPemasukan;
    TextView txtPengeluaran;
    Button btnTambah;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        databaseHelper = new DatabaseHelper(this);
        try {

            databaseHelper.getReadableDatabase();

            Toast.makeText(
                    this,
                    "Database FinTrack berhasil terhubung!",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Database gagal: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();

        }

        // Menghubungkan komponen XML
        txtSaldo = findViewById(R.id.txtSaldo);
        txtPemasukan = findViewById(R.id.txtPemasukan);
        txtPengeluaran = findViewById(R.id.txtPengeluaran);
        btnTambah = findViewById(R.id.btnTambah);

        // Data sementara
        txtSaldo.setText("Rp 1.500.000");
        txtPemasukan.setText("Rp 2.000.000");
        txtPengeluaran.setText("Rp 500.000");

        //Tombol tambah transaksi
        btnTambah.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    TambahTransaksiActivity.class
            );

            startActivity(intent);

        });
    }
}
