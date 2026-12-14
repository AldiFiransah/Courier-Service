/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kampus.courierservice.model;
import java.io.Serializable;
import java.time.LocalDate;

/**
 *
 * @author NABIL MUHAMMAD S
 */

// Superclass
public abstract class Paket implements Serializable {
    private static final long serialVersionUID = 1L;

    // Encapsulation
    private String idPelanggan;
    private String tujuan;
    private int berat;
    private String resi;
    private String namaKurir;
    private String namaPaket;

    public static int paketTerdaftar = 0;

    // Atribut dengan nilai default agar aman saat deserialisasi
    protected String kategoriPaket = "Umum";
    protected LocalDate tanggalKirim = LocalDate.now();
    protected String catatanPaket = "-";
    protected boolean asuransiPrioritas = false;
    protected String statusPengiriman = "Diproses di Gudang";

    //    Constructor
    public Paket(String idPelanggan, String tujuan, int berat, String resi, String namaKurir, String namaPaket) throws Exception {

        if (berat <= 0 || resi == null || resi.trim().isEmpty()) {
            throw new Exception("[ERROR] Terdapat kesalahan input pada berat atau resi");
        }

        setIdPenerima(idPelanggan);
        setTujuan(tujuan);
        setBerat(berat);
        setResi(resi);
        setNamaKurir(namaKurir);
        setNamaEkspedisi(namaPaket);
    }

    //    Setter
    public void setIdPenerima(String idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public void setTujuan(String tujuan) {
        this.tujuan = tujuan;
    }

    public void setBerat(int berat) throws Exception {
        if (berat <= 0) {
            throw new Exception("Berat yang dimasukkan salah!");
        } else {
            this.berat = berat;
        }
    }

    //    Setter
    public void setResi(String resi) {
        if (resi == null || resi.trim().isEmpty()) {
            throw new IllegalArgumentException("Kesalahan input resi!");
        }
        this.resi = resi;
    }

    public void setNamaKurir(String namaKurir) {
        this.namaKurir = namaKurir;
    }

    public void setNamaEkspedisi(String namaPaket) {
        this.namaPaket = namaPaket;
    }

    //    Getter
    public String getIdPelanggan() {
        return this.idPelanggan;
    }

    public String getTujuan() {
        return this.tujuan;
    }

    public int getBerat() {
        return this.berat;
    }

    public String getKodeResi() {
        return this.resi;
    }

    public String getNamaKurir() {
        return this.namaKurir;
    }

    public String getNamaEkspedisi() {
        return this.namaPaket;
    }

//    Akan dioverride
    public abstract void infoPaket();

    public abstract double hitungBiaya();

    public abstract void prosesPengiriman();

    public abstract void deskripsiLayanan();

    public String getInfoTeks(){
        return String.format("Pelanggan -> %s | Tujuan -> %s | Berat -> %d | Resi -> %s | Nama Kurir -> %s | Nama Paket -> %s",
            this.idPelanggan, this.tujuan, this.berat, this.resi, this.namaKurir, this.namaPaket);
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }

    public String getResi() {
        return resi;
    }

    public String getNamaPaket() {
        return namaPaket;
    }

    public static int getPaketTerdaftar() {
        return paketTerdaftar;
    }

    public String getKategoriPaket(){
        return (kategoriPaket == null) ? "Umum" : kategoriPaket;
    }

    public void setKategoriPaket(String kategoriPaket){
        this.kategoriPaket = kategoriPaket;
    }

    public LocalDate getTanggalKirim(){
        return tanggalKirim;
    }

    public void setTanggalKirim(LocalDate tanggalKirim){
        this.tanggalKirim = tanggalKirim;
    }

    public String getCatatanPaket(){
        return (catatanPaket == null || catatanPaket.isBlank()) ? "-" : catatanPaket;
    }

    public void setCatatanPaket(String catatanPaket){
        this.catatanPaket = catatanPaket;
    }

    public boolean isAsuransiPrioritas(){
        return asuransiPrioritas;
    }

    public void setAsuransiPrioritas(boolean asuransiPrioritas){
        this.asuransiPrioritas = asuransiPrioritas;
    }

    public String getStatusPengiriman(){
        return (statusPengiriman == null) ? "Diproses di Gudang" : statusPengiriman;
    }
    public void setStatusPengiriman(String statusPengiriman){
        this.statusPengiriman = statusPengiriman;
    }

    // Method untuk menampilkan detail lengkap paket pada Alert saat ListView di double click
    public String getDetailLengkap(){
        String tgl = (tanggalKirim != null) ? tanggalKirim.toString() : "-";
        String prioritas = asuransiPrioritas ? "Ya (Satu Kota / Prioritas)" : "Tidak (Standar)";

        return String.format(
             "%-16s : %s%n"
            + "%-16s : %s%n"
            + "%-16s : %s%n"
            + "%-16s : %d kg%n"
            + "%-16s : %s%n"
            + "%-16s : %s%n"
            + "%-16s : %s%n"
            + "%-16s : %s%n"
            + "%-16s : %s%n"
            + "%-16s : Rp%.0f%n"
            + "%-16s : %s",
            "Id Pelanggan", getIdPelanggan(),
            "Nama Paket", getNamaPaket(),
            "Tujuan", getTujuan(),
            "Berat", getBerat(),
            "Kode Resi", getKodeResi(),
            "Nama Kurir", getNamaKurir(),
            "Kategori Barang", kategoriPaket,
            "Tanggal Kirim", tgl,
            "Opsi Prioritas", prioritas,
            "Biaya Pengiriman", hitungBiaya(),
            "Catatan", getCatatanPaket()
        );
    }
}