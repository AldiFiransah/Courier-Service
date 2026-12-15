# Sistem Manajemen Toko Komputer (JavaFX MVC)

## Pengenalan Aplikasi

Proyek yang saya presentasikan hari ini adalah **Sistem Manajemen Toko Komputer** berbasis JavaFX dengan arsitektur **Model-View-Controller (MVC)**. Aplikasi ini merupakan hasil pengembangan bertahap selama praktikum, mulai dari pembuatan class dasar, pewarisan, koleksi data, penyimpanan file, hingga antarmuka grafis.

Secara fungsi, aplikasi ini digunakan operator toko untuk mengelola stok unit komputer—baik **Laptop** maupun **PC Desktop**—mendaftarkan data pelanggan, serta mencatat transaksi penjualan ke dalam file penyimpanan lokal.

Untuk menjaga prinsip **Separation of Concerns**, kode program saya pisahkan ke dalam empat paket utama:
- **Pertama, paket `model`** yang menyimpan data dan seluruh aturan bisnis toko secara murni tanpa ketergantungan pada library JavaFX.
- **Kedua, paket `view` dan berkas `FXML`** yang mengatur tampilan antarmuka serta dialog peringatan.
- **Ketiga, paket `controller`** yang menghubungkan aksi pengguna di layar ke pengolahan data di model.
- **Keempat, paket `test`** yang berisi pengujian otomatis untuk memastikan logika di lapisan model berjalan benar.

---

## Fitur Utama Aplikasi

1. **Otentikasi Operator (`LoginView.fxml`):**
   - Validasi kredensial operator dengan penanganan event keyboard (`Enter` untuk masuk dan `ESC` untuk membersihkan seluruh kolom input).
2. **Manajemen Unit Komputer (`Tab Manajemen Unit`):**
   - Form input dinamis yang menyesuaikan jenis perangkat (**Baterai (Wh)** untuk *Laptop* dan **Tipe Casing** untuk *PC Desktop*).
   - Validasi input form lengkap dengan penanda bingkai merah dan dialog peringatan.
   - Pencarian langsung (*live search*), pencarian nama tepat (*exact search*), dialog detail unit saat klik ganda (`MouseEvent`), fitur **Upgrade RAM** (`ChoiceDialog`), serta konfirmasi penghapusan unit.
3. **Manajemen Pelanggan (`Tab Manajemen Pelanggan`):**
   - Pendaftaran pelanggan baru dengan validasi format ID (`P01`–`P9999`) dan format email berbasis Regex.
   - Pencegahan duplikasi ID Pelanggan secara otomatis di lapisan Model.
4. **Transaksi Penjualan & Persistensi Data (`Tab Penjualan & Log`):**
   - Pencatatan riwayat transaksi secara *append* ke berkas teks `log_transaksi.txt`.
   - Penyimpanan dan pemuatan seluruh objek inventaris dan pelanggan secara biner ke berkas `data_toko.dat` (mendukung shortcut global `Ctrl + S` serta konfirmasi simpan otomatis saat jendela ditutup).

---

## Demonstrasi Fitur Aplikasi

1. **Halaman Login & Perpindahan Scene:**
   - Dimulai dari halaman **Login Operator** yang diatur oleh `LoginView.fxml` dan `LoginController`. Saat tombol `ESC` ditekan, seluruh kolom input otomatis dibersihkan. Operator masuk menggunakan akun `aldi` dan password `aldi0403`.
   - Setelah login berhasil, kelas utama `Sistem_Toko_Komputer` memuat tampilan dashboard menggunakan `FXMLLoader` non-statis dan mengirimkan satu objek `TokoKomputer` ke dalam `DashboardController` melalui mekanisme **Dependency Injection** lewat method `initData()` agar seluruh halaman menggunakan sumber data yang sama.
2. **Tab Manajemen Unit (Inheritance, Polymorphism, & Validasi):**
   - Pada tab **Manajemen Unit**, diterapkan konsep **Inheritance** di mana kelas induk `Komputer` diturunkan menjadi dua subclass, yaitu `Laptop` dan `PCDesktop`. Saat memilih **Laptop**, kolom input berubah menjadi **Baterai (Wh)**, sedangkan saat memilih **PC Desktop**, kolomnya berubah menjadi **Tipe Casing**.
   - Jika tombol **Tambah Unit** ditekan dalam keadaan kosong, sistem memvalidasi input dan menandai kolom wajib dengan bingkai merah beserta pesan kesalahannya.
   - Saat data unit valid ditambahkan, unit tersimpan ke dalam `ArrayList<Komputer>` di lapisan Model dan tampil di `ListView` sebelah kanan menggunakan **Polymorphism** (override `getInfoTeks()`). Operator juga dapat melakukan pencarian langsung (*live search*), klik ganda baris unit (`MouseEvent`) untuk melihat detail lengkap, serta menambah kapasitas memori melalui tombol **Upgrade RAM** (`ChoiceDialog`) yang menerapkan kontrak interface `DapatDiupgrade`.
3. **Tab Manajemen Pelanggan (`HashMap` & Aturan Bisnis):**
   - Pada tab **Manajemen Pelanggan**, data pelanggan disimpan di lapisan Model menggunakan `HashMap<String, Pelanggan>` dengan ID Pelanggan sebagai kuncinya.
   - Konstruktor `Pelanggan` memvalidasi format ID dan email menggunakan Regex, sementara lapisan Model (`TokoKomputer`) langsung menolak apabila operator mencoba mendaftarkan ID Pelanggan yang duplikat.
4. **Tab Penjualan & Log serta Simpan Data (File I/O & Serialization):**
   - Pada tab **Penjualan & Log**, saat transaksi diproses, objek `TransaksiPenjualan` mengaktifkan garansi unit melalui interface `DapatGaransi` dan menuliskan struk riwayat transaksi ke dalam berkas teks `log_transaksi.txt` menggunakan `FileWriter` di dalam blok `try-with-resources`.
   - Untuk menyimpan seluruh perubahan data agar tidak hilang saat aplikasi ditutup, operator dapat menekan shortcut `Ctrl + S` atau tombol **Simpan (.dat)**. Seluruh koleksi unit dan pelanggan diserialisasi ke berkas biner `data_toko.dat` menggunakan `ObjectOutputStream`, sehingga ketika aplikasi dibuka kembali, seluruh data terakhir dimuat ulang secara otomatis.

---

## Struktur Paket Proyek

```text
Sistem_Toko_Komputer/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/mycompany/sistem_toko_komputer/
    │   │   ├── Launcher.java
    │   │   ├── Sistem_Toko_Komputer.java
    │   │   ├── controller/
    │   │   │   ├── DashboardController.java
    │   │   │   └── LoginController.java
    │   │   ├── model/
    │   │   │   ├── DapatDiupgrade.java
    │   │   │   ├── DapatGaransi.java
    │   │   │   ├── Komputer.java
    │   │   │   ├── Laptop.java
    │   │   │   ├── LayananService.java
    │   │   │   ├── PCDesktop.java
    │   │   │   ├── Pelanggan.java
    │   │   │   ├── ProdukTidakDitemukanException.java
    │   │   │   ├── TokoKomputer.java
    │   │   │   └── TransaksiPenjualan.java
    │   │   └── view/
    │   │       └── DialogHelper.java
    │   └── resources/fxml/
    │       ├── DashboardView.fxml
    │       └── LoginView.fxml
    └── test/java/com/mycompany/sistem_toko_komputer/test/
        └── ModelTest.java
```

---

## Penerapan Konsep PBO

- **Encapsulation:** Atribut entitas menggunakan modifier `private`/`protected` dengan validasi pada konstruktor, serta koleksi dikembalikan melalui `Collections.unmodifiableList(...)` agar tidak dapat dimodifikasi langsung dari luar Model.
- **Inheritance:** Kelas abstrak `Komputer` diturunkan menjadi `Laptop` dan `PCDesktop`.
- **Polymorphism:** Override method `getInfoTeks()` dan `hitungBiayaPerawatan()` pada `Laptop` dan `PCDesktop`, serta penerapan interface `DapatDiupgrade` dan `DapatGaransi`.
- **Composition:** Kelas `TokoKomputer` memiliki komponen objek `LayananService`.
- **Exception Handling:** Penanganan `NumberFormatException`, `IllegalArgumentException`, `IOException`, serta *custom checked exception* `ProdukTidakDitemukanException`.
- **File I/O & Serialization:** Serialisasi objek biner ke `data_toko.dat` (`ObjectOutputStream` / `ObjectInputStream`) dan pencatatan log teks ke `log_transaksi.txt` (`FileWriter` / `Scanner`) menggunakan blok `try-with-resources`.

---

## Prasyarat & Cara Menjalankan

### Prasyarat Sistem
- **Java Development Kit (JDK):** JDK 17 atau JDK 21
- **Apache Maven:** Versi 3.8 atau lebih baru
- **JavaFX SDK / Maven Plugin:** Terkonfigurasi otomatis di `pom.xml`

### Langkah Eksekusi via Terminal
1. **Kompilasi proyek dan unduh dependensi:**
   ```bash
   mvn clean test-compile
   ```

2. **Menjalankan Unit & Integration Test (`ModelTest` dengan `-ea`):**
   - **Linux / macOS:**
     ```bash
     java -ea -cp target/test-classes:target/classes com.mycompany.sistem_toko_komputer.test.ModelTest
     ```
   - **Windows:**
     ```bash
     java -ea -cp target/test-classes;target/classes com.mycompany.sistem_toko_komputer.test.ModelTest
     ```

3. **Menjalankan Aplikasi GUI JavaFX:**
   ```bash
   mvn javafx:run
   ```

### Kredensial Login Default
- **Username:** `aldi`
- **Password:** `aldi0403`
