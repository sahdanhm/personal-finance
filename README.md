# Personal Finance & Investment Simulator

![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-blue)
![SQLite](https://img.shields.io/badge/Database-SQLite-003B57?logo=sqlite)
![Platform](https://img.shields.io/badge/Platform-Desktop-lightgrey)

Aplikasi desktop berbasis Java untuk mengelola keuangan pribadi, merencanakan target tabungan, mengukur profil risiko investor, serta mensimulasikan proyeksi keuntungan dan kerugian portofolio investasi secara aman tanpa menggunakan dana nyata.

---

## Fitur Utama

- **Pencatatan Arus Kas:** Catat pemasukan dan pengeluaran berdasarkan kategori dengan sinkronisasi saldo kas otomatis dan validasi agar saldo tidak negatif.
- **Riwayat & Filter Transaksi:** Telusuri seluruh mutasi transaksi dengan filter jenis transaksi, kategori, dan rentang tanggal.
- **Tabungan & Target Keuangan:** Buat target tabungan lengkap dengan nominal tujuan, tenggat waktu, setoran/penarikan dari kas, dan *progress bar* pencapaian.
- **Kuesioner Profil Risiko:** Ukur toleransi risiko (Konservatif, Moderat, atau Agresif) untuk memberikan peringatan atau penolakan otomatis saat membeli aset berisiko tinggi.
- **Transaksi Aset Investasi:** Beli dan jual instrumen investasi (**Saham**, **Reksa Dana**, **Obligasi**) dari katalog menggunakan saldo kas.
- **Simulasi Portofolio:** Proyeksikan nilai investasi selama 1–12 periode dalam skenario pasar **Naik**, **Stabil**, atau **Turun**, lalu pilih untuk menerapkan hasil ke portofolio atau mengabaikannya.
- **Laporan Keuangan:** Pantau ringkasan pemasukan, pengeluaran, tabungan, untung/rugi investasi, hingga total kekayaan bersih dalam satu layar.
- **Panel Administrator:** Kelola katalog produk investasi (tambah, ubah, hapus) dan atur persentase skenario simulasi.

---

## Teknologi yang Digunakan

- **Bahasa Pemrograman:** Java (JDK 17+)
- **Antarmuka (GUI):** Java Swing
- **Basis Data:** SQLite (`sqlite-jdbc-3.46.1.0`)
- **Logging:** SLF4J (`slf4j-api`, `slf4j-nop`)

---

## Mulai Cepat (Getting Started)

### Prasyarat

- **Java Development Kit (JDK)** versi 17 atau lebih baru.
- **Git** untuk mengunduh repository.

### Instalasi

1. Clone repository ini:
   ```bash
   git clone https://github.com/USERNAME/PersonalFinanceSimulator.git
   cd PersonalFinanceSimulator
   ```

2. Pastikan pustaka `.jar` sudah tersedia di folder `lib/`. Jika belum, jalankan skrip pengunduh:
   ```bash
   chmod +x download-lib.sh run.sh test.sh
   ./download-lib.sh
   ```

### Menjalankan Aplikasi

**Melalui Terminal (Linux / macOS / Git Bash):**
```bash
./run.sh
```

**Melalui IDE (NetBeans / IntelliJ IDEA / VS Code):**
1. Buka proyek dan pastikan seluruh file `.jar` di folder `lib/` telah ditambahkan ke *Classpath / Libraries*.
2. Jalankan file `src/com/financesim/Main.java`.

> Saat pertama kali dijalankan, aplikasi akan membuat berkas basis data `finance_sim.db` secara otomatis beserta akun peran (`Pengguna` dan `Administrator`), kategori transaksi, dan katalog aset awal.

### Menjalankan Pengujian

Untuk menjalankan *suite* pengujian otomatis pada basis data uji terisolasi:
```bash
./test.sh
```
Atau jalankan langsung `src/com/financesim/test/PengujianOtomatis.java` dari IDE.

---

## Struktur Proyek

```text
PersonalFinanceSimulator/
├── lib/                        # Pustaka eksternal (SQLite JDBC & SLF4J)
├── src/com/financesim/
│   ├── Main.java               # Entry point aplikasi
│   ├── enums/                  # Enumerasi domain
│   ├── exception/              # Custom exception handling
│   ├── model/                  # Entitas & logika bisnis
│   ├── repository/             # Akses basis data SQLite
│   ├── service/                # Layanan & orkestrasi fitur
│   ├── ui/                     # Antarmuka Java Swing
│   └── test/                   # Pengujian otomatis
├── download-lib.sh             # Skrip pengunduh library
├── run.sh                      # Skrip menjalankan aplikasi
└── test.sh                     # Skrip menjalankan pengujian
```

---

## Tim Pengembang

Proyek ini dikembangkan oleh mahasiswa Program Studi Informatika, Universitas Siliwangi:

- **Rizka Fitriya Anwar** — Object-Oriented Analysis (OOA)
- **Ilham Nul Fajar** — Object-Oriented Design (OOD)
- **Muhammad Syahdan Husna Mubarok** — Object-Oriented Programming (OOP) & Testing

---

## Catatan

Aplikasi ini bersifat *standalone desktop* untuk keperluan simulasi dan edukasi. Data harga aset dan pergerakan pasar tidak terhubung ke layanan perbankan atau bursa saham nyata.