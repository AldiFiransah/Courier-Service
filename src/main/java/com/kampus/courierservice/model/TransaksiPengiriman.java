/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kampus.courierservice.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

import com.kampus.courierservice.Pelanggan;
/**
 *
 * @author NABIL MUHAMMAD S
 */

// Asosiasi
public class TransaksiPengiriman {

    // Method lama tetap dipertahankan
    public static void prosesKirim(Pelanggan pelanggan, Paket paket) {
        System.out.println("\n ===== INFORMASI PENGIRIMAN =====");
        System.out.println("Penerima        : " + pelanggan.getNamaPelanggan() + " | ID Pelanggan : " + pelanggan.getIdPelanggan());
        System.out.println("Paket           : " + paket.getKodeResi());
        System.out.println("Status          : Berhasil tercatat.");

        if (paket instanceof DapatDilacak) {
            ((DapatDilacak) paket).lacakPaket(paket.getKodeResi());
        }

        System.out.println("======================================");

        try (FileWriter writeLog = new FileWriter("log_kirim.txt", true)) {
            String log = "Penerima: " + pelanggan.getNamaPelanggan() + " | Item: " + paket.getKodeResi() + "\n";
            writeLog.write(log);
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal Menulis log kirim ke file. " + e.getMessage());
        }
    }

    // Method baru untuk GUI: mencatat log_kirim.txt dan mengembalikan struk ke Alert
    public static String prosesKirimGUI(Pelanggan pelanggan, Paket paket, LocalDate tanggalKirim) {
        StringBuilder struk = new StringBuilder();
        struk.append("Penerima / Pelanggan : ").append(pelanggan.getNamaPelanggan())
             .append(" (").append(pelanggan.getIdPelanggan()).append(")\n");
        struk.append("Kode Resi            : ").append(paket.getKodeResi()).append("\n");
        struk.append("Nama Paket           : ").append(paket.getNamaPaket()).append("\n");
        struk.append("Tujuan               : ").append(paket.getTujuan()).append("\n");
        struk.append("Kurir                : ").append(paket.getNamaKurir()).append("\n");
        struk.append("Tanggal Kirim        : ").append(tanggalKirim).append("\n");
        struk.append("Total Biaya          : Rp").append(String.format("%.0f", paket.hitungBiaya())).append("\n");

        if (paket instanceof DapatDilacak) {
            ((DapatDilacak) paket).lacakPaket(paket.getKodeResi());
            struk.append("Fitur Lacak          : Mendukung pelacakan real-time.\n");
        } else {
            struk.append("Fitur Lacak          : Pelacakan standar bea cukai.\n");
        }

        try (FileWriter writeLog = new FileWriter("log_kirim.txt", true)) {
            String log = "[" + tanggalKirim + "] Penerima: " + pelanggan.getNamaPelanggan()
                    + " (" + pelanggan.getIdPelanggan() + ") | Resi: " + paket.getKodeResi()
                    + " | Paket: " + paket.getNamaPaket() + " -> " + paket.getTujuan()
                    + " | Biaya: Rp" + String.format("%.0f", paket.hitungBiaya()) + "\n";
            writeLog.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_kirim.txt: ").append(e.getMessage());
        }

        return struk.toString();
    }
}