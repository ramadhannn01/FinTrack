package com.example.fintrack;

public class Transaksi {

    private int id;
    private String judul;
    private double jumlah;
    private String kategori;
    private String tipe;
    private String tanggal;
    private String catatan;

    public Transaksi(int id, String judul, double jumlah,
                     String kategori, String tipe,
                     String tanggal, String catatan) {

        this.id = id;
        this.judul = judul;
        this.jumlah = jumlah;
        this.kategori = kategori;
        this.tipe = tipe;
        this.tanggal = tanggal;
        this.catatan = catatan;
    }

    public int getId() {
        return id;
    }

    public String getJudul() {
        return judul;
    }

    public double getJumlah() {
        return jumlah;
    }

    public String getKategori() {
        return kategori;
    }

    public String getTipe() {
        return tipe;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getCatatan() {
        return catatan;
    }
}

