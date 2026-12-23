package com.example.fintrack;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.fintrack.database.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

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
        
        //menghubungkan komponen xml
        edtJudul = findViewById(R.id.edtJudul);
        edtJumlah = findViewById(R.id.edtJumlah);
        edtTanggal = findViewById(R.id.edtTanggal);
        edtCatatan = findViewById(R.id.edtCatatan);
        spnTipe = findViewById(R.id.spnTipe);
        spnKategori = findViewById(R.id.spnKategori);
        btnSimpan = findViewById(R.id.btnSimpan);

        //pilihan jenis transaksi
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
                "Belanja",
                "Lainnya"

        };
        ArrayAdapter<String> adapterKategori =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        kategori
                );
        adapterKategori.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spnKategori.setAdapter(adapterKategori);
        
        //Tanggal Otomatis
        String tanggalSekarang =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                ).format(new Date());
        edtTanggal.setText(tanggalSekarang);
        
        //tombol simpan
        btnSimpan.setOnClickListener(v -> simpanTransaksi());

    }

    private void simpanTransaksi() {
        String judul =
                edtJudul.getText().toString().trim();
        String jumlahText =
                edtJumlah.getText().toString().trim();
        String tipe =
                spnTipe.getSelectedItem().toString();
        String kategori =
                spnKategori.getSelectedItem().toString();
        String tanggal =
                edtTanggal.getText().toString().trim();
        String catatan =
                edtCatatan.getText().toString().trim();

        if (judul.isEmpty() ||
                jumlahText.isEmpty() ||
                tanggal.isEmpty()) {

            Toast.makeText(
                    this,
                    "Mohon lengkapi data transaksi!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }
        try {
            double jumlah = Double.parseDouble(jumlahText);
            if (jumlah <= 0) {
                Toast.makeText(
                        this,
                        "Jumlah harus lebih dari 0!",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }
            // Menyimpan ke database
            boolean berhasil =
                    databaseHelper.tambahTransaksi(
                            judul,
                            jumlah,
                            kategori,
                            tipe,
                            tanggal,
                            catatan
                    );
            if (berhasil) {
                Toast.makeText(
                        this,
                        "Transaksi berhasil disimpan!",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            } else {
                Toast.makeText(
                        this,
                        "Gagal menyimpan transaksi!",
                        Toast.LENGTH_SHORT
                ).show();
            }
        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Jumlah uang tidak valid!",
                    Toast.LENGTH_SHORT
            ).show();

        }

    }
}