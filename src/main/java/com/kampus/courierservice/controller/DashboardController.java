package com.kampus.courierservice.controller;

import com.kampus.courierservice.model.*;
import com.kampus.courierservice.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {
    private SistemEkspedisi ngawiHub;
    private Runnable onLogOutCallBack;
    private final List<Integer> indeksTampil = new ArrayList<>();

    // ----- Top & Bottom -----
    @FXML
    private Label lblJudulEkspedisi;
    @FXML
    private Label lblAdminAktif;
    @FXML
    private Label lblStatusBar;
    @FXML
    private Label lblStatistik;

    // ----- TAB 1: MANAJEMEN PAKET -----
    @FXML
    private ToggleGroup tgJenisPaket;
    @FXML
    private RadioButton rbReguler;
    @FXML
    private RadioButton rbExpress;
    @FXML
    private RadioButton rbSameDay;
    @FXML
    private RadioButton rbInternasional;

    @FXML
    private TextField tfIdPelanggan;
    @FXML
    private Label lblErrorIdPelanggan;
    @FXML
    private TextField tfNamaPaket;
    @FXML
    private Label lblErrorNamaPaket;
    @FXML
    private ComboBox<String> cbKategoriPaket;
    @FXML
    private Label lblErrorKategoriPaket;
    @FXML
    private TextField tfTujuan;
    @FXML
    private Label lblErrorTujuan;
    @FXML
    private TextField tfBerat;
    @FXML
    private Label lblErrorBerat;
    @FXML
    private TextField tfResi;
    @FXML
    private Label lblErrorResi;
    @FXML
    private TextField tfNamaKurir;
    @FXML
    private Label lblErrorNamaKurir;
    @FXML
    private DatePicker dpTanggalKirim;
    @FXML
    private Label lblErrorTanggal;
    @FXML
    private Label lblKhusus;
    @FXML
    private TextField tfKhusus;
    @FXML
    private Label lblErrorKhusus;
    @FXML
    private TextArea taCatatan;
    @FXML
    private CheckBox chkSatuKota;

    @FXML
    private TextField tfCariPaket;
    @FXML
    private ListView<String> lvPaket;

    // --- TAB 2: MANAJEMEN PELANGGAN ---
    @FXML
    private TextField tfRegIdPelanggan;
    @FXML
    private Label lblErrorRegId;
    @FXML
    private TextField tfRegNamaPelanggan;
    @FXML
    private Label lblErrorRegNama;
    @FXML
    private TextField tfRegEmail;
    @FXML
    private Label lblErrorRegEmail;
    @FXML
    private TextArea tfRegAlamat;
    @FXML
    private Label lblErrorRegAlamat;
    @FXML
    private CheckBox chkSetujuSyarat;
    @FXML
    private Label lblErrorSetuju;
    @FXML
    private ListView<String> lvPelanggan;

    // --- TAB 3: PENGIRIMAN & LOG ---
    @FXML
    private TextField tfIdPelangganKirim;
    @FXML
    private ComboBox<String> cbPilihPaket;
    @FXML
    private DatePicker dpTanggalProses;
    @FXML
    private TextArea taLogKirim;

    @FXML
    public void initialize() {
        cbKategoriPaket.getItems().addAll(
                "Elektronik", "Dokumen Penting", "Pakaian & Aksesoris",
                "Makanan & Minuman", "Barang Pecah Belah", "Umum");
        dpTanggalKirim.setValue(LocalDate.now());
        dpTanggalProses.setValue(LocalDate.now());
    }

    public void initData(SistemEkspedisi sistem, String namaAdmin, Runnable onLogout) {
        this.ngawiHub = sistem;
        this.onLogOutCallBack = onLogout;

        lblJudulEkspedisi.setText(ngawiHub.getNamaEkspedisi().toUpperCase());
        lblAdminAktif.setText("Admin: " + namaAdmin);
        refreshSemuaTampilan();
    }

    // ================================================================
    // TAB 1: EVENT HANDLING, VALIDASI, ERROR HANDLING & DIALOG PAKET
    // ================================================================

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbReguler.isSelected()) {
            lblKhusus.setText("Estimasi Hari:");
            tfKhusus.setPromptText("Contoh: 3 (Hari)");
        } else if (rbExpress.isSelected()) {
            lblKhusus.setText("Estimasi Jam:");
            tfKhusus.setPromptText("Contoh: 6 (Jam)");
        } else if (rbSameDay.isSelected()) {
            lblKhusus.setText("Jarak ekspedisi (km):");
            tfKhusus.setPromptText("Contoh: 18 (km)");
        } else {
            lblKhusus.setText("Biaya cukai (Rp):");
            tfKhusus.setStyle("");
        }
    }

    // 1. Pemanfaatan parameter ActionEvent (getSource) untuk 2 tombol berbeda
    @FXML
    private void handleAksiPaket(ActionEvent event) {
        Button sumber = (Button) event.getSource();

        if ("btnTambahPaket".equals(sumber.getId())) {
            prosesTambahPaket();
        } else if ("btnResetPaket".equals(sumber.getId())) {
            resetFormPaket();
            lblStatusBar.setText("Form input paket dibersihkan.");
        }
    }

    // 2. Pemanfaatan parameter KeyEvent
    @FXML
    private void handleKeyFormPaket(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahPaket();
        }
    }

    @FXML
    private void handleAksiLayanan(ActionEvent event) {
        try {
            int idxList = lvPaket.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException(
                        "Pilih terlebih dahulu satu paket pada daftar sebelum mengecek layanan.");
            }

            Paket terpilih = ngawiHub.getPaket(indeksTampil.get(idxList));
            List<String> opsiAksi = List.of("Lacak Paket (DapatDilacak)", "Cek Ketentuan Pembatalan (DapatDibatalkan)");

            Optional<String> pilihan = DialogHelper.tampilkanPilihan(
                    "Cek Kontrak Interface Paket",
                    "Paket: " + terpilih.getNamaPaket() + " (" + terpilih.getKodeResi() + ")",
                    "Pilih pemeriksaan fitur layanan:",
                    opsiAksi.get(0),
                    opsiAksi);

            pilihan.ifPresent(aksi -> {
                if (aksi.startsWith("Lacak")) {
                    if (terpilih instanceof DapatDilacak) {
                        ((DapatDilacak) terpilih).lacakPaket(terpilih.getKodeResi());
                        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pelacakan Aktif",
                                "Paket " + terpilih.getKodeResi() + " mendukung interface DapatDilacak.\n"
                                        + "Paket sedang dalam proses pengantaran oleh kurir " + terpilih.getNamaKurir()
                                        + ".");
                    } else {
                        DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                                "Jenis paket ini tidak menerapkan kontrak DapatDilacak.");
                    }
                } else {
                    if (terpilih instanceof DapatDibatalkan) {
                        ((DapatDibatalkan) terpilih).dapatDibatalkan();
                        String infoBatal = (terpilih instanceof PaketReguler)
                                ? "Paket Reguler dapat dibatalkan selagi belum diantar ekspedisi."
                                : "Jenis paket ini menerapkan DapatDibatalkan namun tidak dapat dibatalkan setelah diproses.";
                        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Info Pembatalan", infoBatal);
                    } else {
                        DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                                "Paket Express tidak menerapkan kontrak DapatDibatalkan.");
                    }
                }
            });

        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    private void prosesTambahPaket() {
        bersihkanErrorPaket();
        boolean isValid = true;

        String idPelanggan = tfIdPelanggan.getText().trim().toUpperCase();
        String namaPaket = tfNamaPaket.getText().trim();
        String kategori = cbKategoriPaket.getValue();
        String tujuan = tfTujuan.getText().trim();
        String teksBerat = tfBerat.getText().trim();
        String resi = tfResi.getText().trim().toUpperCase();
        String namaKurir = tfNamaKurir.getText().trim();
        LocalDate tanggalKirim = dpTanggalKirim.getValue();
        String teksKhusus = tfKhusus.getText().trim();

        // Validasi 1 : Presence & Format Regex ID Pelanggan

        if (idPelanggan.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID Pelanggan wajib diisi");
            isValid = false;
        } else if (!idPelanggan.matches("^P\\d{3}$")) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "Format ID harus P diikuti 3 angka (cth. P001");
            isValid = false;
        }

        // Validasi 2 : Presence & Length Check Nama Paket
        if (namaPaket.isEmpty()) {
            setErrorField(tfNamaPaket, lblErrorNamaPaket, "Nama paket minimal terdiri dari 3 karakter.");
            isValid = false;
        }

        // Validasi 3 : Null Check ComboBox Kategori
        if (kategori == null) {
            cbKategoriPaket.setStyle("-fx-border-color: #dc2626;");
            lblErrorKategoriPaket.setText("Silahkan pilih kategori barang.");
            isValid = false;
        }

        if (tujuan.isEmpty()) {
            setErrorField(tfTujuan, lblErrorTujuan, "Kota tujuan wajib diisi");
            isValid = false;
        }

        if (teksBerat.isEmpty()) {
            setErrorField(tfBerat, lblErrorBerat, "Berat paket wajib diisi");
            isValid = false;
        }

        // VALIDASI 4: Regex & Uniqueness Kode Resi
        if (resi.isEmpty()) {
            setErrorField(tfResi, lblErrorResi, "Kode resi wajib diisi.");
            isValid = false;
        } else if (!resi.matches("^[A-Z0-9]{5,12}$")) {
            setErrorField(tfResi, lblErrorResi, "Resi harus terdiri dari 5-12 huruf atau angka.");
            isValid = false;
        }

        if (namaKurir.isEmpty()) {
            setErrorField(tfNamaKurir, lblErrorNamaKurir, "Nama kurir wajib diisi.");
            isValid = false;
        }

        // VALIDASI 5: Null & Range Check DatePicker
        if (tanggalKirim == null) {
            dpTanggalKirim.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal kirim wajib dipilih.");
            isValid = false;
        } else if (tanggalKirim.isBefore(LocalDate.now())) {
            dpTanggalKirim.setStyle("-fx-border-color: #dc2626");
            lblErrorTanggal.setText("Tanggal kirim tidak boleh sebelum hari ini.");
            isValid = false;
        }

        if (teksKhusus.isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom atribut layanan ini wajib diisi");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Paket Belum Valid",
                    "Periksa kembali kolom yang ditandai merah sebelum menyimpan data paket."

            );
            return;
        }

        // ERROR HANDLING BERLAPIS: NumberFormatException, IllegalArgumentException,
        // Exception

        try {
            int berat = Integer.parseInt(teksBerat);
            int nilaiKhusus = Integer.parseInt(teksKhusus);

            if (berat <= 0 || berat > 500) {
                throw new IllegalArgumentException("Berat paket harus berada di antara 1 kg hingga 500 kg.");
            }

            if (nilaiKhusus <= 0) {
                throw new IllegalArgumentException("Nilai atribut khusus layanan harus lebih dari 0.");
            }

            Paket paketBaru;

            if (rbReguler.isSelected()) {
                paketBaru = new PaketReguler(idPelanggan, tujuan, berat, resi, namaKurir, namaPaket, nilaiKhusus);
            } else if (rbExpress.isSelected()) {
                paketBaru = new PaketExpress(idPelanggan, tujuan, berat, resi, namaKurir, namaPaket, nilaiKhusus);
            } else if (rbSameDay.isSelected()) {
                paketBaru = new PaketSameDay(idPelanggan, tujuan, berat, resi, namaKurir, namaPaket, nilaiKhusus,
                        chkSatuKota.isSelected());
            } else {
                paketBaru = new PaketInternasional(idPelanggan, tujuan, berat, resi, namaKurir, namaPaket, nilaiKhusus);
            }

            // Metadata tambahan dari form input
            paketBaru.setKategoriPaket(kategori);
            paketBaru.setTanggalKirim(tanggalKirim);
            paketBaru.setCatatanPaket(taCatatan.getText().trim());
            paketBaru.setAsuransiPrioritas(chkSatuKota.isSelected());

            ngawiHub.tambahPaket(paketBaru);
            resetFormPaket();
            refreshSemuaTampilan();

            lblStatusBar.setText("Paket \"" + namaPaket + "\" (Resi: " + resi + ")" + "berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Paket berhasil ditambahkan ke " + ngawiHub.getNamaEkspedisi() + ".");

        } catch (NumberFormatException e) {
            setErrorField(tfBerat, lblErrorBerat, "Pastikan berat & atribut layanan angka bulat.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan" + "Nilai di luar rentang", e.getMessage());
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Paket Ditolak", e.getMessage());
        }

        catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal menambahkan paket", e.getMessage());
            e.printStackTrace();
        }
    }

    // 3. KeyEvent Live Search
    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListPaket(tfCariPaket.getText());
        lblStatusBar.setText("Filter pencarian aktif: \"" + tfCariPaket.getText() + "\"");

    }

    // 4. MouseEvent: Klik Ganda (getClickCount) & Klik Kanan
    // (MouseButton.SECONDARY, getX/getY)
    @FXML
    private void handleKlikDaftarPaket(MouseEvent event) {
        int idxList = lvPaket.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            return;
        }

        Paket terpilih = ngawiHub.getPaket(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanDetailPaket("Detail Paket Ekspedisi",
                    terpilih.getNamaPaket() + "(" + terpilih.getKodeResi() + ")", terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f). Gunakan tombol di bawah untuk Cek layanan/hapus.",
                    terpilih.getKodeResi(), event.getX(), event.getY()));
        }
    }

    // 5. TextInputDialog + Custom Business Exception (PaketTidakDitemukanException)
    @FXML
    private void handleCariResiExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Paket (Exact Resi)", "Pencarian Kode Resi Tepat",
                "Masukkan kode resi lengkap paket:", "");

        hasil.ifPresent(resiCari -> {
            if (resiCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong",
                        "Kode resi pencarian tidak boleh kosong.");
                return;
            }
            try {
                Paket ditemukan = ngawiHub.cariPaketObjek(resiCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Paket Ditemukan",
                        "Resi: " + ditemukan.getKodeResi(), ditemukan.getDetailLengkap());

            } catch (PaketTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan", "Custom Exception Tertangkap",
                        e.getMessage());
            }
        });
    }

    // 6. ChoiceDialog<String> untuk Memperbarui Status Pengiriman Paket
    @FXML
    private void handleUbahStatusPaket(ActionEvent event) {
        try {
            int idxList = lvPaket.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu paket pada daftar sebelum mengubah status.");
            }

            Paket terpilih = ngawiHub.getPaket(indeksTampil.get(idxList));
            List<String> pilihanStatus = List.of(
                    "Diproses di Gudang",
                    "Sedang Dikirim Kurir",
                    "Transit di Hub Kota",
                    "Terkirim ke Penerima");

            Optional<String> hasilStatus = DialogHelper.tampilkanPilihan(
                    "Perbarui Status Paket",
                    "Paket: " + terpilih.getNamaPaket() + " (" + terpilih.getKodeResi() + ")",
                    "Pilih status pengiriman terbaru:",
                    terpilih.getStatusPengiriman(),
                    pilihanStatus);

            hasilStatus.ifPresent(statusBaru -> {
                terpilih.setStatusPengiriman(statusBaru);
                refreshSemuaTampilan();
                lblStatusBar.setText("Status resi " + terpilih.getKodeResi() + " diubah menjadi: " + statusBaru);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Status Diperbarui",
                        "Status pengiriman paket berhasil diubah menjadi \"" + statusBaru + "\".");
            });

        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    // 7. AlertType.CONFIRMATION untuk Hapus Data Paket
    @FXML
    private void handleHapusPaket(ActionEvent event) {
        int idxList = lvPaket.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih paket yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }
        int idxAsli = indeksTampil.get(idxList);
        Paket target = ngawiHub.getPaket(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi("Konfirmasi Penghapusan",
                "Hapus Paket Resi:" + target.getKodeResi(),
                "Apakah anda ingin menghapus paket \"" + target.getNamaPaket() + "\" secara permanen?");

        if (setuju) {
            ngawiHub.hapusPaket(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Paket resi \"" + target.getKodeResi() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data paket berhasil dihapus.");
        }
    }

    // =========================================================================
    // TAB 2: REGISTRASI PELANGGAN (VALIDASI REGEX, LENGTH, UNIQUENESS, CHECKBOX)
    // =========================================================================

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPelanggan".equals(sumber.getId())) {
            resetFormPelanggan();
            return;
        }

        bersihkanErrorPelanggan();
        boolean isValid = true;

        String id = tfRegIdPelanggan.getText().trim().toUpperCase();
        String nama = tfRegNamaPelanggan.getText().trim();
        String email = tfRegEmail.getText().trim();
        String alamat = tfRegAlamat.getText().trim();

        // Validasi Presence + Regex P001 + Business Rule Uniqueness
        if (id.isEmpty()) {
            setErrorField(tfRegIdPelanggan, lblErrorRegId, "ID Pelanggan wajib diisi.");
            isValid = false;
        } else if (!id.matches("^P\\d{3}$")) {
            setErrorField(tfRegIdPelanggan, lblErrorRegId, "ID harus diawali huruf P dan 3 digit angka (cth: P001).");
            isValid = false;
        }

        // Validasi Presence + Length Check
        if (nama.isEmpty()) {
            setErrorField(tfRegNamaPelanggan, lblErrorRegNama, "Nama lengkap pelanggan wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfRegNamaPelanggan, lblErrorRegNama, "Nama minimal 3 karakter.");
            isValid = false;
        }

        // Validasi Format Email menggunakan Regex
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfRegEmail, lblErrorRegEmail, "Format email tidak valid (cth: nama@domain.com).");
            isValid = false;
        }

        if (alamat.isEmpty()) {
            tfRegAlamat.setStyle("-fx-border-color: #dc2626;");
            lblErrorRegAlamat.setText("Alamat pengirim wajib diisi.");
            isValid = false;
        }

        // Validasi CheckBox persetujuan
        if (!chkSetujuSyarat.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui syarat & ketentuan ekspedisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan Gagal",
                    "Periksa kembali kolom ID Pelanggan, Nama, Email, Alamat, dan persetujuan syarat.");
            return;
        }

        try {
            ngawiHub.tambahPelanggan(new Pelanggan(id, nama, email, alamat));
        } catch (IllegalArgumentException e) {
            setErrorField(tfRegIdPelanggan, lblErrorRegId, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pendafaran Ditolak", e.getMessage());
            return;
        }

        resetFormPelanggan();
        refreshSemuaTampilan();

        lblStatusBar.setText("Pelanggan baru terdaftar: " + nama + " (" + id + ")");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                "Pelanggan " + nama + " berhasil didaftarkan ke HashMap sistem ekspedisi.");
    }

    // =========================================================================
    // TAB 3: DISPATCH PENGIRIMAN (ASSOCIATION) & FILE I/O LOG
    // =========================================================================

    @FXML
    private void handleProsesKirim(ActionEvent event) throws IOException {
        String idPelanggan = tfIdPelangganKirim.getText().trim().toUpperCase();
        int idxPaket = cbPilihPaket.getSelectionModel().getSelectedIndex();
        LocalDate tglProses = dpTanggalProses.getValue();

        if (idPelanggan.isEmpty() || idxPaket < 0 || tglProses == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi ID Pelanggan, pilihan paket, dan tanggal dispatch pengiriman.");
            return;
        }

        Pelanggan pengirim = ngawiHub.getPelanggan(idPelanggan);
        if (pengirim == null) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Pelanggan Tidak Ditemukan",
                    "ID Pelanggan \"" + idPelanggan
                            + "\" belum terdaftar. Daftarkan di tab Manajemen Pelanggan terlebih dahulu.");
            return;
        }

        Paket itemPaket = ngawiHub.getPaket(idxPaket);
        try {
            String struk = ngawiHub.prosesKirimGUI(pengirim, itemPaket, tglProses);
            refreshSemuaTampilan();

            lblStatusBar.setText("Pengiriman resi " + itemPaket.getKodeResi() + " diproses untuk " + pengirim.getNamaPelanggan() + ".");

            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Pengiriman Paket", "Pengiriman Berhasil", struk);
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pengiriman ditolak", e.getMessage());
        }
        catch(IOException e){
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Mencatat Pengirman", e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogKirim.setText(ngawiHub.bacaLogKirimTeks());
        lblStatusBar.setText("File log_kirim.txt berhasil dimuat ulang.");
    }

    // =========================================================================
    // AKSI TOOLBAR TOP (TEXT INPUT DIALOG, SIMPAN, LOGOUT)
    // =========================================================================

    @FXML
    private void handleUbahNamaHub(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Hub Ekspedisi", "Pembaruan Identitas Sistem",
                "Masukkan nama hub ekspedisi baru:", ngawiHub.getNamaEkspedisi());

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek",
                        "Nama hub ekspedisi minimal 3 karakter.");
            } else {
                ngawiHub.setNamaEkspedisi(namaBaru.trim());
                lblJudulEkspedisi.setText(ngawiHub.getNamaEkspedisi().toUpperCase());
                lblStatusBar.setText("Nama hub diubah menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        if (simpanData()) {
            lblStatusBar.setText("Data tersimpan ke data_ekspedisi_mvc.dat");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                    "Data paket dan pelanggan telah disimpan.");
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Kembali ke Login",
                "Simpan data dan kembali ke halaman login?");

        if (setuju && simpanData()) {
            onLogOutCallBack.run();
        }
    }

    private boolean simpanData() {
        try {
            ngawiHub.simpanFile();
            return true;
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan", e.getMessage());
            return false;
        }
    }

    // =========================================================================
    // HELPER INTERNAL PEMBARUAN UI & RESET
    // =========================================================================

    private void refreshSemuaTampilan() {
        muatListPaket(tfCariPaket.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : ngawiHub.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.getIdPelanggan() + " - " + p.getNamaPelanggan()
                    + " (" + p.getEmailPelanggan() + ") | " + p.getAlamatPelanggan());
        }

        cbPilihPaket.getItems().clear();
        for (Paket p : ngawiHub.getDaftarPaket()) {
            cbPilihPaket.getItems().add("[" + p.getKodeResi() + "] " + p.getNamaPaket()
                    + " -> " + p.getTujuan() + " (" + p.getStatusPengiriman() + ")");
        }

        taLogKirim.setText(ngawiHub.bacaLogKirimTeks());
        lblStatistik.setText("Paket: " + ngawiHub.getJumlahPaket()
                + " | Pelanggan: " + ngawiHub.getJumlahPelanggan());
    }

    private void muatListPaket(String filter) {
        lvPaket.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<Paket> semua = ngawiHub.getDaftarPaket();

        for (int i = 0; i < semua.size(); i++) {
            Paket p = semua.get(i);
            boolean cocok = kunci.isEmpty()
                    || p.getIdPelanggan().toLowerCase().contains(kunci)
                    || p.getKodeResi().toLowerCase().contains(kunci)
                    || p.getNamaPaket().toLowerCase().contains(kunci);

            if (cocok) {
                lvPaket.getItems().add((indeksTampil.size() + 1) + ". " + p.getInfoTeks()
                        + " [" + p.getStatusPengiriman() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorPaket() {
        tfIdPelanggan.setStyle("");
        lblErrorIdPelanggan.setText("");
        tfNamaPaket.setStyle("");
        lblErrorNamaPaket.setText("");
        cbKategoriPaket.setStyle("");
        lblErrorKategoriPaket.setText("");
        tfTujuan.setStyle("");
        lblErrorTujuan.setText("");
        tfBerat.setStyle("");
        lblErrorBerat.setText("");
        tfResi.setStyle("");
        lblErrorResi.setText("");
        tfNamaKurir.setStyle("");
        lblErrorNamaKurir.setText("");
        dpTanggalKirim.setStyle("");
        lblErrorTanggal.setText("");
        tfKhusus.setStyle("");
        lblErrorKhusus.setText("");
    }

    private void resetFormPaket() {
        bersihkanErrorPaket();
        tfIdPelanggan.clear();
        tfNamaPaket.clear();
        cbKategoriPaket.setValue(null);
        tfTujuan.clear();
        tfBerat.clear();
        tfResi.clear();
        tfNamaKurir.clear();
        dpTanggalKirim.setValue(LocalDate.now());
        tfKhusus.clear();
        taCatatan.clear();
        chkSatuKota.setSelected(false);
    }

    private void bersihkanErrorPelanggan() {
        tfRegIdPelanggan.setStyle("");
        lblErrorRegId.setText("");
        tfRegNamaPelanggan.setStyle("");
        lblErrorRegNama.setText("");
        tfRegEmail.setStyle("");
        lblErrorRegEmail.setText("");
        tfRegAlamat.setStyle("");
        lblErrorRegAlamat.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormPelanggan() {
        bersihkanErrorPelanggan();
        tfRegIdPelanggan.clear();
        tfRegNamaPelanggan.clear();
        tfRegEmail.clear();
        tfRegAlamat.clear();
        chkSetujuSyarat.setSelected(false);
    }
}