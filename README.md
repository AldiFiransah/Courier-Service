# CourierService

CourierService adalah aplikasi desktop untuk mengelola paket, pelanggan, dan pengiriman di Ngawi Hub. Project ini dibuat untuk praktikum Pemrograman Berorientasi Objek dan demo UAP dengan JavaFX, FXML, Maven, dan pola MVC.

## Fitur

| Bagian | Yang bisa dilakukan |
| --- | --- |
| **Manajemen Paket** | Tambah paket Reguler, Express, Same Day, atau Internasional. Cari paket berdasarkan ID pelanggan, resi, atau nama paket, klik ganda untuk membuka detail, dan hapus paket terpilih. |
| **Manajemen Pelanggan** | Daftarkan pelanggan baru dengan validasi format ID dan email. Sistem menolak ID yang sudah terdaftar. |
| **Pengiriman & Log** | Proses pengiriman dengan ID pelanggan yang sesuai, lihat struk dan status paket, serta baca riwayat pengiriman. |

## Menjalankan aplikasi

**Prasyarat** · JDK 25 atau lebih baru dan Maven. Dependensi JavaFX 26 diatur di [`pom.xml`](pom.xml).

1. Buka folder project di NetBeans atau clone repositori dan masuk ke foldernya.

   ```bash
   git clone https://github.com/NabilMShandy/Courier-Service.git
   cd Courier-Service
   ```

2. Siapkan resource JavaFX. Pada struktur repo saat ini, pindahkan `LoginView.fxml`, `DashboardView.fxml`, dan `CourierColors.css` dari `src/main/java/com/kampus/courierservice/view/` ke folder berikut agar Maven menyertakannya saat build.

   ```text
   src/main/resources/com/kampus/courierservice/view/
   ├── LoginView.fxml
   ├── DashboardView.fxml
   └── CourierColors.css
   ```

3. Dari folder yang berisi `pom.xml`, jalankan aplikasi melalui Maven.

   ```bash
   mvn clean javafx:run
   ```

4. Masuk menggunakan akun demo dengan username **`admin`** dan password **`676767`**.

Jika muncul `Location is not set` saat membuka aplikasi, periksa lokasi ketiga resource pada langkah 2.

## Alur demo

1. Daftarkan pelanggan dengan ID `P001`.
2. Tambahkan paket Reguler untuk `P001` dengan resi `DEMO001`. Klik ganda pada paket untuk melihat detailnya.
3. Proses paket tersebut di tab **Pengiriman & Log**. Tunjukkan struk dan status **Sedang Dikirim Kurir**.
4. Klik **Simpan (.dat)** atau tekan **Ctrl+S**. Tutup aplikasi dengan konfirmasi simpan, lalu buka kembali untuk menunjukkan bahwa data dan status paket termuat kembali.

## Arsitektur MVC

| Komponen | Tanggung jawab | Kode |
| --- | --- | --- |
| **Model** | `Paket` dan `Pelanggan` mewakili data yang dapat diserialisasi. `SistemEkspedisi` mengelola koleksi, aturan bisnis, dan File I/O. | [Paket](src/main/java/com/kampus/courierservice/model/Paket.java) · [Pelanggan](src/main/java/com/kampus/courierservice/Pelanggan.java) · [SistemEkspedisi](src/main/java/com/kampus/courierservice/model/SistemEkspedisi.java) |
| **View** | FXML mendefinisikan struktur tampilan. `fx:controller`, `fx:id`, dan `onAction` menghubungkan tampilan dengan controller. | [Login](src/main/java/com/kampus/courierservice/view/LoginView.fxml) · [Dashboard](src/main/java/com/kampus/courierservice/view/DashboardView.fxml) |
| **Controller** | Membaca input, memanggil model, dan memperbarui daftar, status, serta dialog. | [LoginController](src/main/java/com/kampus/courierservice/controller/LoginController.java) · [DashboardController](src/main/java/com/kampus/courierservice/controller/DashboardController.java) |
| **Titik masuk** | `Launcher` menjalankan `MainApp`. `MainApp` memuat data dan FXML, mengambil controller lewat `loader.getController()`, lalu menyerahkan model dengan `initData(...)`. | [Launcher](src/main/java/com/kampus/courierservice/Launcher.java) · [MainApp](src/main/java/com/kampus/courierservice/MainApp.java) |

## Penyimpanan data

- **`data_ekspedisi_mvc.dat`** menyimpan daftar paket dan pelanggan lewat Java Serialization. Aplikasi membaca file ini saat dibuka dan menyimpannya dari tombol **Simpan**, **Ctrl+S**, atau saat pengguna mengonfirmasi logout atau penutupan aplikasi.
- **`log_kirim.txt`** menyimpan riwayat transaksi pengiriman. Setiap pengiriman yang berhasil menambahkan satu entri.

Kedua file dibuat di direktori kerja aplikasi, biasanya folder yang berisi `pom.xml` saat dijalankan melalui Maven.

Dibuat dengan ☕ dan 🎶
