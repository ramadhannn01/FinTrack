package com.example.fintrack;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fintrack.database.DatabaseHelper;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class TransaksiAdapter extends RecyclerView.Adapter<TransaksiAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Transaksi> daftarTransaksi;
    private DatabaseHelper databaseHelper;

    public TransaksiAdapter(Context context,
                            ArrayList<Transaksi> daftarTransaksi,
                            DatabaseHelper databaseHelper) {

        this.context = context;
        this.daftarTransaksi = daftarTransaksi;
        this.databaseHelper = databaseHelper;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtJudul, txtKategori, txtTanggal, txtJumlah;
        Button btnEdit, btnHapus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtJudul = itemView.findViewById(R.id.txtJudulTransaksi);
            txtKategori = itemView.findViewById(R.id.txtKategoriTransaksi);
            txtTanggal = itemView.findViewById(R.id.txtTanggalTransaksi);
            txtJumlah = itemView.findViewById(R.id.txtJumlahTransaksi);

            btnEdit = itemView.findViewById(R.id.btnEditTransaksi);
            btnHapus = itemView.findViewById(R.id.btnHapusTransaksi);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context).inflate(
                R.layout.item_transaksi,
                parent,
                false
        );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Transaksi transaksi = daftarTransaksi.get(position);

        holder.txtJudul.setText(transaksi.getJudul());
        holder.txtKategori.setText(transaksi.getKategori());
        holder.txtTanggal.setText(transaksi.getTanggal());

        boolean pemasukan = transaksi.getTipe() != null
                && transaksi.getTipe().trim()
                .equalsIgnoreCase("Pemasukan");

        if (pemasukan) {
            holder.txtJumlah.setText("+ " + formatRupiah(transaksi.getJumlah()));
            holder.txtJumlah.setTextColor(0xFF16A34A);
        } else {
            holder.txtJumlah.setText("- " + formatRupiah(transaksi.getJumlah()));
            holder.txtJumlah.setTextColor(0xFFDC2626);
        }

        // EDIT TRANSAKSI
        holder.btnEdit.setOnClickListener(v -> {

            Intent intent = new Intent(context, EditTransaksiActivity.class);

            intent.putExtra("id", transaksi.getId());

            context.startActivity(intent);
        });

        // HAPUS TRANSAKSI

        holder.btnHapus.setOnClickListener(v -> {

            new AlertDialog.Builder(context)
                    .setTitle("Hapus Transaksi")
                    .setMessage("Yakin ingin menghapus transaksi ini?")
                    .setPositiveButton("Hapus", (dialog, which) -> {

                        boolean berhasil = databaseHelper.hapusTransaksi(
                                transaksi.getId()
                        );

                        if (berhasil) {

                            Toast.makeText(
                                    context,
                                    "Transaksi berhasil dihapus",
                                    Toast.LENGTH_SHORT
                            ).show();

                            if (context instanceof MainActivity) {
                                ((MainActivity) context).refreshDashboard();
                            }

                        } else {

                            Toast.makeText(
                                    context,
                                    "Gagal menghapus transaksi",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });

    }

    @Override
    public int getItemCount() {
        return daftarTransaksi.size();
    }

    private String formatRupiah(double nominal) {

        NumberFormat format = NumberFormat.getCurrencyInstance(
                new Locale("id", "ID")
        );

        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);

        return format.format(nominal);
    }
}
