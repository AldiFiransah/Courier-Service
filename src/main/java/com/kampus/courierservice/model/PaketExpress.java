/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kampus.courierservice.model;

/**
 *
 * @author NABIL MUHAMMAD S
 */

// Inhertance dari Paket
public class PaketExpress extends Paket implements DapatDilacak {

    private int estimasiJam;
    protected final static double tarifExpress = 8000;

    public PaketExpress(String idPelanggan, String tujuan, int berat, String resi, String namaKurir, String namaPaket, int estimasiJam) throws Exception{
        
        if(berat <= 0 || estimasiJam <= 0 || resi == null || resi.trim().isEmpty()){
            throw new Exception(" [ERROR] Terdapat kesalahan input pada berat atau estimasi jam!");
        }
        
        super(idPelanggan, tujuan, berat, resi, namaKurir, namaPaket);
        this.estimasiJam = estimasiJam;
    }

    public int getEstimasiJam() {
        return this.estimasiJam;
    }

    @Override
    public double hitungBiaya() {
        
        //  Jika berat > 15 Kg, berat sekarang dikurangi 15 lalu dikali tarif express
        if (getBerat() > 15) {
            return (getBerat() * tarifExpress) + ((getBerat() - 15) * tarifExpress);
        } 
        
        // dibawah atau sama dengan 15, berat dikali tarif express
        else {
            return getBerat() * tarifExpress;
        }
    }

    @Override
    public void infoPaket() {
        System.out.println("=======================================================================================================================================================================================================================================");
        System.out.printf("Paket Express | ID Pelanggan: %-20s | Tujuan: %-20s | Berat: %.2f kg | Resi: %-18s | Nama Kurir: %-15s | Nama Ekspedisi: %-15s  | Estimasi Jam: %2d jam%n", getIdPelanggan(), getTujuan(), getBerat(), getKodeResi(), getNamaKurir(), getNamaEkspedisi(), getEstimasiJam());
        System.out.println("=======================================================================================================================================================================================================================================");
        System.out.println();
        System.out.println("Biaya pengiriman: Rp" + hitungBiaya());
        System.out.println("Paket terdaftar: " + Paket.paketTerdaftar);
        System.out.println();
    }

    @Override
    public void prosesPengiriman() {
        System.out.println("Paket express dikirim dengan mobil prioritas atau melalui jalur udara.\n");
        System.out.println("=======================================================================================================================================================================================================================================\n");
    }

    @Override
    public void lacakPaket(String resi) {
        System.out.println("\n========== PELACAKAN PAKET ==========");
        System.out.println("Nomor Resi : " + getKodeResi());
        System.out.println("Status     : Paket sedang diantar dengan kendaraan prioritas.");
        System.out.println("Informasi  : Paket Express dapat dilacak secara real-time melalui aplikasi.");
        System.out.println("=====================================");
    }

    @Override
    public void deskripsiLayanan() {
        System.out.println("Layanan Express dengan estimasi kedatangan lebih cepat.");
    }

    @Override
    public String getInfoTeks(){
        return String.format("Pelanggan -> %s | Tujuan -> %s | Berat -> %d | Resi -> %s | Nama Kurir -> %s | Nama Paket -> %s",
            getIdPelanggan(), getTujuan(), getBerat(), getResi(), getNamaKurir(), getNamaPaket());
    }
}
