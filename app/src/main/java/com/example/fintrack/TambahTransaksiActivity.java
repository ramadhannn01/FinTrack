package com.example.fintrack;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.fintrack.database.DatabaseHelper;

public class TambahTransaksiActivity extends AppCompatActivity {
    EditText edtJudul, edtJumlah, edtTanggal, edtCatatan;
    Spinner spnTipe, spnKategori;
    Button btnSimpan;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_transaksi);

        databaseHelper = new DatabaseHelper(this);

        edtJudul = findViewById(R.id.edtJudul);
        edtJumlah = findViewById(R.id.edtJumlah);
        edtTanggal = findViewById(R.id.edtTanggal);
        edtCatatan = findViewById(R.id.edtCatatan);
        spnTipe = findViewById(R.id.spnTipe);
        spnKategori = findViewById(R.id.spnKategori);
        btnSimpan = findViewById(R.id.btnSimpan);

        String[] tipe = {
                "pemasukan",
                "pengeluaran"
        };

        ArrayAdapter<String> adapterTipe =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        tipe
                );
        adapterTipe.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spnTipe.setAdapter(adapterTipe);

        String[] kategori = {
                "Gaji",
                "Uang saku",
                "Makanan",
                "Transportasi",
                ""

        };

    }
}