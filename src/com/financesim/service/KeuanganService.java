package com.financesim.service;

import com.financesim.enums.JenisKategori;
import com.financesim.exception.InputTidakValidException;
import com.financesim.exception.PenyimpananException;
import com.financesim.exception.SaldoTidakCukupException;
import com.financesim.model.AkunKeuangan;
import com.financesim.model.Kategori;
import com.financesim.model.Pemasukan;
import com.financesim.model.Pengeluaran;
import com.financesim.model.Pengguna;
import com.financesim.model.TargetTabungan;
import com.financesim.model.Transaksi;
import com.financesim.repository.KeuanganRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class KeuanganService {
    private final KeuanganRepository repository;

    public KeuanganService(KeuanganRepository repository) {
        this.repository = repository;
    }

    public List<Kategori> getSemuaKategori() throws PenyimpananException {
        return repository.muatSemuaKategori();
    }

    public List<Kategori> getKategoriByJenis(JenisKategori jenis) throws PenyimpananException {
        List<Kategori> hasil = new ArrayList<>();
        for (Kategori k : repository.muatSemuaKategori()) {
            if (k.getJenis() == jenis) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public Transaksi catatPemasukan(Pengguna pengguna, LocalDate tanggal, BigDecimal nominal,
                                    Kategori kategori, String keterangan)
            throws InputTidakValidException, SaldoTidakCukupException, PenyimpananException {
        if (kategori == null || kategori.getJenis() != JenisKategori.PEMASUKAN) {
            throw new InputTidakValidException("Kategori yang dipilih harus berjenis PEMASUKAN.");
        }
        Pemasukan pemasukan = new Pemasukan(tanggal, nominal, kategori, keterangan);
        AkunKeuangan akun = pengguna.getAkunKeuangan();
        akun.catatTransaksi(pemasukan);
        repository.simpanTransaksiDanSaldo(akun, pemasukan);
        return pemasukan;
    }

    public Transaksi catatPengeluaran(Pengguna pengguna, LocalDate tanggal, BigDecimal nominal,
                                      Kategori kategori, String keterangan)
            throws InputTidakValidException, SaldoTidakCukupException, PenyimpananException {
        if (kategori == null || kategori.getJenis() != JenisKategori.PENGELUARAN) {
            throw new InputTidakValidException("Kategori yang dipilih harus berjenis PENGELUARAN.");
        }
        Pengeluaran pengeluaran = new Pengeluaran(tanggal, nominal, kategori, keterangan);
        AkunKeuangan akun = pengguna.getAkunKeuangan();
        akun.catatTransaksi(pengeluaran);
        repository.simpanTransaksiDanSaldo(akun, pengeluaran);
        return pengeluaran;
    }

    public List<Transaksi> filterRiwayat(Pengguna pengguna, LocalDate dari, LocalDate sampai, Kategori kategori) {
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : pengguna.getAkunKeuangan().getDaftarTransaksi()) {
            if (dari != null && t.getTanggal().isBefore(dari)) {
                continue;
            }
            if (sampai != null && t.getTanggal().isAfter(sampai)) {
                continue;
            }
            if (kategori != null && t.getKategori().getIdKategori() != kategori.getIdKategori()) {
                continue;
            }
            hasil.add(t);
        }
        return hasil;
    }

    public TargetTabungan buatTargetTabungan(Pengguna pengguna, String namaTarget,
                                             BigDecimal nominalTarget, LocalDate tenggat)
            throws InputTidakValidException, PenyimpananException {
        TargetTabungan target = new TargetTabungan(namaTarget, nominalTarget, tenggat);
        AkunKeuangan akun = pengguna.getAkunKeuangan();
        akun.tambahTargetTabungan(target);
        repository.simpanTargetTabungan(akun, target);
        return target;
    }

    public void setorTabungan(Pengguna pengguna, TargetTabungan target, BigDecimal nominal)
            throws InputTidakValidException, SaldoTidakCukupException, PenyimpananException {
        AkunKeuangan akun = pengguna.getAkunKeuangan();
        akun.setorTabungan(target, nominal);
        repository.simpanPerubahanTabungan(akun, target);
    }

    public void tarikTabungan(Pengguna pengguna, TargetTabungan target, BigDecimal nominal)
            throws InputTidakValidException, SaldoTidakCukupException, PenyimpananException {
        AkunKeuangan akun = pengguna.getAkunKeuangan();
        akun.tarikTabungan(target, nominal);
        repository.simpanPerubahanTabungan(akun, target);
    }
}
