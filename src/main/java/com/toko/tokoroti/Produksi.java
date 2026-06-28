package com.toko.tokoroti;

import java.time.LocalDate;

/**
 * Model class untuk data Produksi Roti
 * Merepresentasikan satu record dari tabel tb_produksi
 */
public class Produksi {
    
    private int id;
    private String kode;
    private String nama;
    private int jumlah;
    private LocalDate tanggal;
    
    /**
     * Constructor dengan parameter
     */
    public Produksi(int id, String kode, String nama, int jumlah, LocalDate tanggal) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
    }
    
    /**
     * Constructor untuk insert (tanpa ID, auto-increment)
     */
    public Produksi(String kode, String nama, int jumlah, LocalDate tanggal) {
        this.kode = kode;
        this.nama = nama;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
    }
    
    /**
     * Getter & Setter
     */
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getKode() {
        return kode;
    }
    
    public void setKode(String kode) {
        this.kode = kode;
    }
    
    public String getNama() {
        return nama;
    }
    
    public void setNama(String nama) {
        this.nama = nama;
    }
    
    public int getJumlah() {
        return jumlah;
    }
    
    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }
    
    public LocalDate getTanggal() {
        return tanggal;
    }
    
    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }
    
    /**
     * toString untuk display
     */
    @Override
    public String toString() {
        return "Produksi{" +
                "id=" + id +
                ", kode='" + kode + '\'' +
                ", nama='" + nama + '\'' +
                ", jumlah=" + jumlah +
                ", tanggal=" + tanggal +
                '}';
    }
}