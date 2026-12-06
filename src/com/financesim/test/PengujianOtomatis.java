package com.financesim.test;

import com.financesim.enums.HasilKesesuaian;
import com.financesim.enums.JenisKategori;
import com.financesim.enums.JenisSkenario;
import com.financesim.enums.KategoriProfil;
import com.financesim.enums.Peran;
import com.financesim.enums.TingkatRisiko;
import com.financesim.exception.AksesDitolakException;
import com.financesim.exception.InputTidakValidException;
import com.financesim.exception.PembelianDitolakException;
import com.financesim.exception.SaldoTidakCukupException;
import com.financesim.model.AsetInvestasi;
import com.financesim.model.HasilSimulasi;
import com.financesim.model.Kategori;
import com.financesim.model.KepemilikanAset;
import com.financesim.model.Pengguna;
import com.financesim.model.Portofolio;
import com.financesim.model.ProfilRisiko;
import com.financesim.model.Saham;
import com.financesim.model.SimulatorInvestasi;
import com.financesim.model.SkenarioSimulasi;
import com.financesim.model.TargetTabungan;
import com.financesim.repository.Database;
import com.financesim.repository.InvestasiRepository;
import com.financesim.repository.KatalogRepository;
import com.financesim.repository.KeuanganRepository;
import com.financesim.repository.PenggunaRepository;
import com.financesim.service.InvestasiService;
import com.financesim.service.KatalogService;
import com.financesim.service.KeuanganService;
import com.financesim.service.ProfilRisikoService;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class PengujianOtomatis {
    private static int lulus = 0;
    private static int gagal = 0;

    private static Database db;
    private static KatalogRepository katalogRepo;
    private static KeuanganRepository keuanganRepo;
    private static InvestasiRepository investasiRepo;
    private static PenggunaRepository penggunaRepo;
    private static KeuanganService keuanganService;
    private static ProfilRisikoService profilService;
    private static InvestasiService investasiService;
    private static KatalogService katalogService;
    private static Pengguna user;
    private static Pengguna admin;

    private static void resetLingkungan() throws Exception {
        String testDb = "test_finance_auto.db";
        Database.setDbPath(testDb);
        File f = new File(testDb);
        if (f.exists()) {
            f.delete();
        }
        db = Database.getInstance();
        db.buatSkema();

        katalogRepo = new KatalogRepository(db);
        keuanganRepo = new KeuanganRepository(db);
        investasiRepo = new InvestasiRepository(db, katalogRepo);
        penggunaRepo = new PenggunaRepository(db, keuanganRepo, investasiRepo);

        keuanganService = new KeuanganService(keuanganRepo);
        profilService = new ProfilRisikoService(penggunaRepo);
        investasiService = new InvestasiService(investasiRepo);
        katalogService = new KatalogService(katalogRepo);

        user = penggunaRepo.muatPenggunaByPeran(Peran.PENGGUNA);
        admin = penggunaRepo.muatPenggunaByPeran(Peran.ADMINISTRATOR);
    }

    private static void assertEqual(Object expected, Object actual, String pesan) {
        if (!expected.equals(actual)) {
            throw new AssertionError(pesan + " | Harapan: " + expected + ", Aktual: " + actual);
        }
    }

    private static void assertTrue(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new AssertionError(pesan);
        }
    }

    private static void jalankanUji(String kode, String deskripsi, RunnableTest test) {
        try {
            resetLingkungan();
            String hasilAktual = test.run();
            lulus++;
            System.out.printf("%-6s | %-45s | LULUS | %s%n", kode, deskripsi, hasilAktual);
        } catch (Throwable t) {
            gagal++;
            System.out.printf("%-6s | %-45s | GAGAL | %s%n", kode, deskripsi, t.getMessage());
        }
    }

    @FunctionalInterface
    interface RunnableTest {
        String run() throws Exception;
    }

    public static void main(String[] args) {
        System.out.println("========================================================================================================");
        System.out.println("  PENGUJIAN OTOMATIS - PERSONAL FINANCE AND INVESTMENT SIMULATOR (D16)");
        System.out.println("========================================================================================================");
        System.out.printf("%-6s | %-45s | %-5s | %s%n", "KODE", "SKENARIO", "STATUS", "HASIL AKTUAL");
        System.out.println("--------------------------------------------------------------------------------------------------------");

        // TC-01: Pemasukan Rp5.000.000 kategori Gaji saat saldo Rp0
        jalankanUji("TC-01", "Pemasukan Rp5.000.000 kategori Gaji", () -> {
            Kategori gaji = keuanganService.getKategoriByJenis(JenisKategori.PEMASUKAN).get(0);
            keuanganService.catatPemasukan(user, LocalDate.now(), new BigDecimal("5000000"), gaji, "Gaji bulanan");
            assertEqual(new BigDecimal("5000000"), user.getAkunKeuangan().getSaldoKas(), "Saldo kas harus 5000000");
            return "Transaksi tersimpan, saldo kas = Rp" + user.getAkunKeuangan().getSaldoKas();
        });

        // TC-02: Pengeluaran nominal 0 ditolak
        jalankanUji("TC-02", "Pengeluaran dengan nominal 0", () -> {
            Kategori makan = keuanganService.getKategoriByJenis(JenisKategori.PENGELUARAN).get(0);
            try {
                keuanganService.catatPengeluaran(user, LocalDate.now(), BigDecimal.ZERO, makan, "Tes 0");
                throw new AssertionError("Seharusnya melempar InputTidakValidException");
            } catch (InputTidakValidException e) {
                assertEqual(BigDecimal.ZERO, user.getAkunKeuangan().getSaldoKas(), "Saldo harus tetap 0");
                return "Ditolak (" + e.getMessage() + "), saldo tetap Rp0";
            }
        });

        // TC-03: Pengeluaran Rp2.000.000 saat saldo Rp1.000.000
        jalankanUji("TC-03", "Pengeluaran melebihi saldo kas", () -> {
            Kategori gaji = keuanganService.getKategoriByJenis(JenisKategori.PEMASUKAN).get(0);
            Kategori makan = keuanganService.getKategoriByJenis(JenisKategori.PENGELUARAN).get(0);
            keuanganService.catatPemasukan(user, LocalDate.now(), new BigDecimal("1000000"), gaji, "Modal awal");
            try {
                keuanganService.catatPengeluaran(user, LocalDate.now(), new BigDecimal("2000000"), makan, "Belanja");
                throw new AssertionError("Seharusnya melempar SaldoTidakCukupException");
            } catch (SaldoTidakCukupException e) {
                assertEqual(new BigDecimal("1000000"), user.getAkunKeuangan().getSaldoKas(), "Saldo harus tetap 1000000");
                return "Ditolak (SaldoTidakCukupException), saldo tetap Rp1000000";
            }
        });

        // TC-04: Tarik Rp600.000 dari tabungan saldo Rp500.000
        jalankanUji("TC-04", "Penarikan melebihi saldo tabungan", () -> {
            Kategori gaji = keuanganService.getKategoriByJenis(JenisKategori.PEMASUKAN).get(0);
            keuanganService.catatPemasukan(user, LocalDate.now(), new BigDecimal("1000000"), gaji, "Gaji");
            TargetTabungan target = keuanganService.buatTargetTabungan(
                    user, "Dana Darurat", new BigDecimal("2000000"), LocalDate.now().plusMonths(6));
            keuanganService.setorTabungan(user, target, new BigDecimal("500000"));
            try {
                keuanganService.tarikTabungan(user, target, new BigDecimal("600000"));
                throw new AssertionError("Seharusnya melempar SaldoTidakCukupException");
            } catch (SaldoTidakCukupException e) {
                assertEqual(new BigDecimal("500000"), target.getSaldoTabungan(), "Saldo tabungan harus tetap 500000");
                return "Ditolak (SaldoTidakCukupException), saldo tabungan tetap Rp500000";
            }
        });

        // TC-05: Target tabungan Rp1.000.000 setor Rp1.000.000 -> progres 100%, tercapai
        jalankanUji("TC-05", "Progres target tabungan 100% tercapai", () -> {
            Kategori gaji = keuanganService.getKategoriByJenis(JenisKategori.PEMASUKAN).get(0);
            keuanganService.catatPemasukan(user, LocalDate.now(), new BigDecimal("2000000"), gaji, "Gaji");
            TargetTabungan target = keuanganService.buatTargetTabungan(
                    user, "Beli Laptop", new BigDecimal("1000000"), LocalDate.now().plusMonths(3));
            keuanganService.setorTabungan(user, target, new BigDecimal("1000000"));
            assertTrue(target.hitungProgres() == 100.0 && target.isTercapai(), "Progres harus 100% dan tercapai");
            return "Progres = " + target.hitungProgres() + "%, status = Tercapai";
        });

        // TC-06: Kuesioner skor 8 -> KONSERVATIF, ulang skor 9 -> MODERAT
        jalankanUji("TC-06", "Penentuan profil risiko skor 8 dan 9", () -> {
            ProfilRisiko p1 = profilService.tentukanProfil(user, new int[]{2, 2, 2, 1, 1});
            assertEqual(KategoriProfil.KONSERVATIF, p1.getKategori(), "Skor 8 harus KONSERVATIF");
            ProfilRisiko p2 = profilService.tentukanProfil(user, new int[]{2, 2, 2, 2, 1});
            assertEqual(KategoriProfil.MODERAT, p2.getKategori(), "Skor 9 harus MODERAT");
            return "Skor 8 -> " + p1.getKategori() + "; Skor 9 -> " + p2.getKategori();
        });

        // TC-07: Profil konservatif beli aset risiko tinggi -> ditolak
        jalankanUji("TC-07", "Konservatif membeli aset risiko tinggi", () -> {
            Kategori gaji = keuanganService.getKategoriByJenis(JenisKategori.PEMASUKAN).get(0);
            keuanganService.catatPemasukan(user, LocalDate.now(), new BigDecimal("5000000"), gaji, "Gaji");
            profilService.tentukanProfil(user, new int[]{1, 1, 1, 1, 1});
            AsetInvestasi sahamTinggi = katalogService.daftarAset().stream()
                    .filter(a -> a.getTingkatRisiko() == TingkatRisiko.TINGGI).findFirst().orElseThrow();
            try {
                investasiService.periksaPembelian(user, sahamTinggi, 1);
                throw new AssertionError("Seharusnya melempar PembelianDitolakException");
            } catch (PembelianDitolakException e) {
                assertTrue(user.getPortofolio().isKosong(), "Portofolio harus tetap kosong");
                assertEqual(new BigDecimal("5000000"), user.getAkunKeuangan().getSaldoKas(), "Saldo tetap 5000000");
                return "Ditolak (PembelianDitolakException), saldo & portofolio tidak berubah";
            }
        });

        // TC-08: Profil konservatif beli aset risiko sedang -> peringatan lalu lanjut
        jalankanUji("TC-08", "Konservatif membeli aset risiko sedang", () -> {
            Kategori gaji = keuanganService.getKategoriByJenis(JenisKategori.PEMASUKAN).get(0);
            keuanganService.catatPemasukan(user, LocalDate.now(), new BigDecimal("5000000"), gaji, "Gaji");
            profilService.tentukanProfil(user, new int[]{1, 1, 1, 1, 1});
            AsetInvestasi reksaSedang = katalogService.daftarAset().stream()
                    .filter(a -> a.getTingkatRisiko() == TingkatRisiko.SEDANG).findFirst().orElseThrow();
            HasilKesesuaian hasil = investasiService.periksaPembelian(user, reksaSedang, 2);
            assertEqual(HasilKesesuaian.PERINGATAN, hasil, "Harus mengembalikan PERINGATAN");
            investasiService.beliAset(user, reksaSedang, 2);
            assertEqual(1, user.getPortofolio().getDaftarKepemilikan().size(), "Aset harus masuk portofolio");
            return "Hasil periksa = PERINGATAN; setelah konfirmasi, pembelian berhasil";
        });

        // TC-09: Saham risiko tinggi Rp1.000.000, skenario NAIK +10%, 1 periode -> Rp1.100.000, untung Rp100.000
        jalankanUji("TC-09", "Simulasi saham +10% selama 1 periode", () -> {
            Kategori gaji = keuanganService.getKategoriByJenis(JenisKategori.PEMASUKAN).get(0);
            keuanganService.catatPemasukan(user, LocalDate.now(), new BigDecimal("5000000"), gaji, "Gaji");
            profilService.tentukanProfil(user, new int[]{3, 3, 3, 3, 3});
            AsetInvestasi stnu = katalogService.daftarAset().stream()
                    .filter(a -> a.getKodeAset().equals("STNU")).findFirst().orElseThrow();
            investasiService.beliAset(user, stnu, 10); // 10 x 100.000 = 1.000.000
            SkenarioSimulasi skenarioNaik = katalogService.daftarSkenario().get(JenisSkenario.NAIK);
            HasilSimulasi hasil = investasiService.jalankanSimulasi(user, skenarioNaik, 1);
            assertEqual(new BigDecimal("1100000"), hasil.getNilaiAkhir(), "Nilai akhir harus 1100000");
            assertEqual(new BigDecimal("100000"), hasil.hitungUntungRugi(), "Untung harus 100000");
            return "Nilai akhir = Rp" + hasil.getNilaiAkhir() + ", untung = Rp" + hasil.hitungUntungRugi();
        });

        // TC-10: Jual aset modal Rp1.000.000 bernilai Rp1.100.000 -> kas +Rp1.100.000, untung Rp100.000
        jalankanUji("TC-10", "Penjualan aset dan hitung untung rugi", () -> {
            Kategori gaji = keuanganService.getKategoriByJenis(JenisKategori.PEMASUKAN).get(0);
            keuanganService.catatPemasukan(user, LocalDate.now(), new BigDecimal("1000000"), gaji, "Modal");
            profilService.tentukanProfil(user, new int[]{3, 3, 3, 3, 3});
            AsetInvestasi stnu = katalogService.daftarAset().stream()
                    .filter(a -> a.getKodeAset().equals("STNU")).findFirst().orElseThrow();
            KepemilikanAset k = investasiService.beliAset(user, stnu, 10);
            SkenarioSimulasi skenarioNaik = katalogService.daftarSkenario().get(JenisSkenario.NAIK);
            HasilSimulasi hasil = investasiService.jalankanSimulasi(user, skenarioNaik, 1);
            investasiService.terapkanHasil(user, hasil);
            BigDecimal untung = investasiService.jualAset(user, k);
            assertEqual(new BigDecimal("1100000"), user.getAkunKeuangan().getSaldoKas(), "Saldo kas harus 1100000");
            assertEqual(new BigDecimal("100000"), untung, "Untung jual harus 100000");
            return "Saldo kas = Rp" + user.getAkunKeuangan().getSaldoKas() + ", untung = Rp" + untung;
        });

        // TC-11: Pengguna non-Admin mencoba ubah katalog -> AksesDitolakException
        jalankanUji("TC-11", "Non-Administrator mencoba ubah katalog", () -> {
            int jumlahAwal = katalogService.daftarAset().size();
            try {
                katalogService.tambahAset(user, "TEST", "Aset Ilegal", "SAHAM", TingkatRisiko.TINGGI, new BigDecimal("50000"));
                throw new AssertionError("Seharusnya melempar AksesDitolakException");
            } catch (AksesDitolakException e) {
                assertEqual(jumlahAwal, katalogService.daftarAset().size(), "Katalog tidak boleh berubah");
                return "Ditolak (AksesDitolakException), katalog tetap " + jumlahAwal + " aset";
            }
        });

        // Bonus Verifikasi NFR-04: Simulasi 12 periode untuk 50 aset < 2 detik
        jalankanUji("NFR04", "Kinerja simulasi 12 periode x 50 aset", () -> {
            Portofolio p = new Portofolio(99);
            for (int i = 1; i <= 50; i++) {
                AsetInvestasi a = new Saham(i, "S" + i, "Saham Uji " + i, TingkatRisiko.TINGGI, new BigDecimal("100000"));
                p.tambahKepemilikan(a, 10);
            }
            SkenarioSimulasi sk = katalogService.daftarSkenario().get(JenisSkenario.NAIK);
            SimulatorInvestasi sim = new SimulatorInvestasi();
            long t0 = System.nanoTime();
            sim.jalankan(p, sk, 12);
            long durasiMs = (System.nanoTime() - t0) / 1_000_000L;
            assertTrue(durasiMs < 2000, "Durasi harus < 2000 ms, aktual: " + durasiMs + " ms");
            return "Selesai dalam " + durasiMs + " ms (< 2000 ms)";
        });

        System.out.println("--------------------------------------------------------------------------------------------------------");
        System.out.printf("RINGKASAN: %d LULUS, %d GAGAL dari %d skenario.%n", lulus, gagal, lulus + gagal);
        System.out.println("========================================================================================================");

        Database.getInstance().tutupKoneksi();
        new File("test_finance_auto.db").delete();

        if (gagal > 0) {
            System.exit(1);
        }
    }
}
