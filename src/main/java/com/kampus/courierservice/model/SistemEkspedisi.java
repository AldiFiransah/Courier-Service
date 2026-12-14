/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kampus.courierservice.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

import com.kampus.courierservice.Pelanggan;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 *
 * @author NABIL MUHAMMAD S
 */
// Induk Sistem
public class SistemEkspedisi {

    private String namaEkspedisi;
    private GudangEkspedisi gudangPaketHub;
    private ArrayList<Paket> daftarPaket;
    private HashMap<String, Pelanggan> daftarPelanggan;

    private static final Path FILE_DATA = Path.of("data_ekspedisi_mvc.dat");

    public SistemEkspedisi(String namaEkspedisi) {
        this.namaEkspedisi = namaEkspedisi;

        // Composition - bergantung mutlak pada class induk
        this.gudangPaketHub = new GudangEkspedisi("NGAWI HUB", 2000, 30000);
        this.daftarPaket = new ArrayList<>();
        this.daftarPelanggan = new HashMap<>();
    }

    // SERIALIZATION MENGUBAH OBJEK MENJADI BINER KE DALAM FILE
    public void simpanFile() throws IOException {
        Path fileSementara = FILE_DATA.resolveSibling("data_ekspedisi_mvc.dat.tmp");

        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(fileSementara))) {
            output.writeObject(daftarPaket);
            output.writeObject(daftarPelanggan);
        }
        Files.move(fileSementara, FILE_DATA, StandardCopyOption.REPLACE_EXISTING);
    }

    @SuppressWarnings("unchecked")
    public void muatFile() throws IOException, ClassNotFoundException {
        if (Files.notExists(FILE_DATA)) {
            return;
        }

        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(FILE_DATA))) {
            ArrayList<Paket> paketTersimpan = (ArrayList<Paket>) input.readObject();
            HashMap<String, Pelanggan> pelangganTersimpan = (HashMap<String, Pelanggan>) input.readObject();

            daftarPaket = paketTersimpan;
            daftarPelanggan = pelangganTersimpan;
            Paket.paketTerdaftar = daftarPaket.size();
        }
    }

    public void bacaLogKirimFile() {
        System.out.println("\n---------- RIWAYAT LOG KIRIM ----------");
        try {
            File fileLog = new File("log_kirim.txt");

            if (!fileLog.exists()) {
                System.out.println("Belum ada riwayat log kirim.");
                return;
            }

            Scanner read = new Scanner(fileLog);

            while (read.hasNextLine()) {
                System.out.println(read.nextLine());
            }

            read.close();
        } catch (Exception e) {
            System.out.println("[ERROR] Gagal membuka file log");
        }
    }

    public void deskripsiEkspedisi() {
        System.out.println("\nEkspedisi " + this.namaEkspedisi);
        gudangPaketHub.informasiGudang();
    }

    public void tambahPaket(Paket paket) {
        String resi = paket.getKodeResi();
        if ((isResiTerdaftar(resi))) {
            throw new IllegalArgumentException("Paket dengan Resi " + resi + " sudah terdaftar.");
        }
        daftarPaket.add(paket);
        Paket.paketTerdaftar = daftarPaket.size();
    }

    public void tambahPelanggan(Pelanggan pelanggan) {
        String id = pelanggan.getIdPelanggan();
        if ((isPelangganTerdaftar(id))) {
            throw new IllegalArgumentException("ID Pelanggan " + id + " sudah terdaftar.");
        }
        daftarPelanggan.put(id, pelanggan);
    }

    public void lihatSemuaPaket() {
        if (daftarPaket.isEmpty()) {
            System.out.println("\nBelum ada paket ditambahkan.\n");
        } else {
            for (int i = 0; i < daftarPaket.size(); i++) {
                System.out.println((i + 1) + ". ");
                daftarPaket.get(i).infoPaket();
            }
        }
    }

    public void cariPaket(String resi) throws Exception {
        System.out.println("Mencari paket dengan kode resi: " + resi);

        boolean ketemu = false;

        for (int i = 0; i < daftarPaket.size(); i++) {
            if (daftarPaket.get(i).getKodeResi().equalsIgnoreCase(resi)) {
                System.out.println("Paket dengan tujuan " + resi + " Ditemukan!");
                daftarPaket.get(i).infoPaket();
                ketemu = true;
            }
        }
        if (!ketemu) {
            throw new PaketTidakDitemukanException("Paket dengan kode resi " + resi + " tidak ditemukan pada sistem!");
        }
    }

    public void cariPelanggan(String idPelanggan) {
        if (daftarPelanggan.containsKey(idPelanggan)) {
            System.out.println("ID ditemukan. -> [Nama: " + daftarPelanggan.get(idPelanggan).getNamaPelanggan() + "]");
        } else {
            System.out.println("Pelanggan tidak terdaftar.");
        }
    }

    public void lihatSemuaPelanggan() {
        System.out.println("Total pelanggan: " + daftarPelanggan.size());

        for (Pelanggan pe : daftarPelanggan.values()) {
            System.out.println("ID Pelanggan: " + pe.getIdPelanggan() + " | Nama: " + pe.getNamaPelanggan());
        }
    }

    public Pelanggan getPelanggan(String id) {
        return daftarPelanggan.get(id);
    }

    public Paket getPaket(int i) {
        return daftarPaket.get(i);
    }

    public int getJumlahPaket() {
        return daftarPaket.size();
    }

    public String getNamaEkspedisi() {
        return this.namaEkspedisi;
    }

    public int getJumlahPelanggan() {
        return this.daftarPelanggan.size();
    }

    // Mengembalikan seluruh daftar paket sebagai string di GUI
    public String getSemuaDaftarPaket() {
        if (daftarPaket.isEmpty()) {
            return "Belum ada paket yang tercatat di sistem.";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarPaket.size(); i++) {
            sb.append(i + 1).append(". ").append(daftarPaket.get(i).getInfoTeks()).append("\n");
        }
        return sb.toString();
    }

    // Pencarian real-time (live search) untuk key event di GUI
    public String cariKoleksiLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaDaftarPaket();
        }

        StringBuilder sb = new StringBuilder();
        int nomor = 1;

        for (Paket k : daftarPaket) {
            if (k.getIdPelanggan().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                sb.append(nomor++).append(". ").append(k.getInfoTeks()).append("\n");
            }
        }

        if (sb.length() == 0) {
            return "Tidak ada koleksi yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }

    public void setNamaEkspedisi(String namaEkspedisi) {
        this.namaEkspedisi = namaEkspedisi;
    }

    public boolean isPelangganTerdaftar(String idPelanggan) {
        return daftarPelanggan.containsKey(idPelanggan);
    }

    public boolean isResiTerdaftar(String kodeResi) {
        for (Paket p : daftarPaket) {
            if (p.getKodeResi().equalsIgnoreCase(kodeResi.trim())) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<Paket> getDaftarPaket() {
        return this.daftarPaket;
    }

    public ArrayList<Pelanggan> getDaftarPelanggan() {
        return new ArrayList<>(this.daftarPelanggan.values());
    }

    public void hapusPaket(int index) {
        if (index < 0 || index >= daftarPaket.size()) {
            throw new IndexOutOfBoundsException("Indeks paket tidak valid.");
        }
        daftarPaket.remove(index);
        Paket.paketTerdaftar = daftarPaket.size();
    }

    // Mengembalikan objek Paket atau Melempar Custom Exception
    // PaketTidakDitemukanException

    public Paket cariPaketObjek(String resi) throws PaketTidakDitemukanException {
        for (Paket p : daftarPaket) {
            if (p.getKodeResi().equalsIgnoreCase(resi.trim())) {
                return p;
            }
        }
        throw new PaketTidakDitemukanException(
                "Paket dengan kode resi \"" + resi + "\"" + "tidak terdaftar di sistem.");
    }

    // Mencatat transaksi pengiriman ke log_kirim.txt dan mengembalikan struk untuk
    // Alert GUI
    public String prosesKirimGUI(Pelanggan pelanggan, Paket paket, java.time.LocalDate tanggalKirim)
            throws IOException {

        if (!pelanggan.getIdPelanggan().equalsIgnoreCase(paket.getIdPelanggan())) {
            throw new IllegalArgumentException("ID Pelanggan tidak cocok dengan paket yang dipilih");
        }
        if (!"Diproses di Gudang".equals(paket.getStatusPengiriman())) {
            throw new IllegalArgumentException("Paket ini sudah diproses.");
        }

        StringBuilder struk = new StringBuilder();

        struk.append("Pelanggan      : ").append(pelanggan.getNamaPelanggan())
                .append(" (").append(pelanggan.getIdPelanggan()).append(")\n");
        struk.append("Kode Resi      : ").append(paket.getKodeResi()).append("\n");
        struk.append("Nama Paket     : ").append(paket.getNamaPaket()).append("\n");
        struk.append("Tujuan         : ").append(paket.getTujuan()).append("\n");
        struk.append("Kurir          : ").append(paket.getNamaKurir()).append("\n");
        struk.append("Tanggal Kirim  : ").append(tanggalKirim).append("\n");
        struk.append("Total Biaya    : Rp").append(String.format("%.0f", paket.hitungBiaya())).append("\n");

        if (paket instanceof DapatDilacak) {
            ((DapatDilacak) paket).lacakPaket(paket.getKodeResi());
            struk.append("Fitur Lacak    : Mendukung pelacakan real-time.\n");
        } else {
            struk.append("Fitur Lacak    : Pelacakan standar bea cukai.\n");
        }

        try (FileWriter pipaTulis = new FileWriter("log_kirim.txt", true)) {
            String log = "[" + tanggalKirim + "] Pelanggan: " + pelanggan.getNamaPelanggan()
                    + " (" + pelanggan.getIdPelanggan() + ") | Resi: " + paket.getKodeResi()
                    + " | Paket: " + paket.getNamaPaket() + " -> " + paket.getTujuan()
                    + " | Biaya: Rp" + String.format("%.0f", paket.hitungBiaya()) + "\n";
            pipaTulis.write(log);
        }
        paket.setStatusPengiriman("Sedang Dikirim Kurir");
        if(paket instanceof DapatDilacak pelacak){
            pelacak.lacakPaket(paket.getKodeResi());
        }
        return struk.toString();
    }

    // Membaca isi log_kirim.txt ke dalam String untuk TextArea GUI
    public String bacaLogKirimTeks() {
        File filelog = new File("log_kirim.txt");
        if (!filelog.exists()) {
            return "Belum ada catatan pengiriman pada log_kirim.txt";
        }

        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(filelog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membuka file log: " + e.getMessage();
        }
        return sb.toString();
    }
}