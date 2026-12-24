package com.example.fintrack;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;

import com.example.fintrack.database.DatabaseHelper;

public class EditTransaksiActivity extends AppCompatActivity {

    EditText edtJudul, edtJumlah, edtKategori,
            edtTanggal, edtCatatan;

    Spinner spinnerTipe;
    Button btnSimpanEdit;

    DatabaseHelper databaseHelper;
    int idTransaksi;

    String[] tipeTransaksi = {
            "Pemasukan", "Pengeluaran"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_transaksi);

        databaseHelper = new DatabaseHelper(this);

        edtJudul = findViewById(R.id.edtJudul);
        edtJumlah = findViewById(R.id.edtJumlah);
        edtKategori = findViewById(R.id.edtKategori);
        edtTanggal = findViewById(R.id.edtTanggal);
        edtCatatan = findViewById(R.id.edtCatatan);

        spinnerTipe = findViewById(R.id.spinnerTipe);
        btnSimpanEdit = findViewById(R.id.btnSimpanEdit);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        tipeTransaksi
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerTipe.setAdapter(adapter);
        idTransaksi = getIntent().getIntExtra("id", -1);
        if (idTransaksi == -1) {
            Toast.makeText(this, "ID transaksi tidak ditemukan",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        muatDataTransaksi();
        btnSimpanEdit.setOnClickListener(v -> simpanPerubahan());
    }

    private void muatDataTransaksi() {

        Cursor cursor = databaseHelper.getReadableDatabase()
                .rawQuery(
                        "SELECT * FROM transaksi WHERE id = ?",
                        new String[]{String.valueOf(idTransaksi)}
                );

        if (cursor.moveToFirst()) {
            edtJudul.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("judul")));
            edtJumlah.setText(String.valueOf(
                    cursor.getDouble(
                            cursor.getColumnIndexOrThrow("jumlah"))));
            String tipe = cursor.getString(
                    cursor.getColumnIndexOrThrow("tipe"));
            spinnerTipe.setSelection(
                    tipe.equalsIgnoreCase("Pemasukan") ? 0 : 1);
            edtKategori.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("kategori")));
            edtTanggal.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("tanggal")));
            edtCatatan.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("catatan")));
        } else {
            Toast.makeText(this, "Transaksi tidak ditemukan",
                    Toast.LENGTH_SHORT).show();
            finish();
        }

        cursor.close();
    }

    private void simpanPerubahan() {

        String judul = edtJudul.getText().toString().trim();
        String jumlahText = edtJumlah.getText().toString().trim();
        String kategori = edtKategori.getText().toString().trim();
        String tanggal = edtTanggal.getText().toString().trim();
        String catatan = edtCatatan.getText().toString().trim();

        if (judul.isEmpty() || jumlahText.isEmpty()
                || kategori.isEmpty() || tanggal.isEmpty()) {

            Toast.makeText(this, "Lengkapi data transaksi",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        double jumlah;

        try {
            jumlah = Double.parseDouble(jumlahText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Nominal tidak valid",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (jumlah <= 0) {
            Toast.makeText(this, "Nominal harus lebih dari 0",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String tipe = spinnerTipe.getSelectedItem().toString();

        boolean berhasil = databaseHelper.editTransaksi(
                idTransaksi,
                judul,
                jumlah,
                kategori,
                tipe,
                tanggal,
                catatan
        );

        if (berhasil) {
            Toast.makeText(this, "Transaksi berhasil diperbarui",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Gagal memperbarui transaksi",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
