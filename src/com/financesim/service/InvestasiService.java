package com.financesim.service;

import com.financesim.enums.HasilKesesuaian;
import com.financesim.exception.InputTidakValidException;
import com.financesim.exception.PembelianDitolakException;
import com.financesim.exception.PenyimpananException;
import com.financesim.exception.SaldoTidakCukupException;
import com.financesim.model.AsetInvestasi;
import com.financesim.model.HasilSimulasi;
import com.financesim.model.KepemilikanAset;
import com.financesim.model.Pengguna;
import com.financesim.model.ProfilRisiko;
import com.financesim.model.SimulatorInvestasi;
import com.financesim.model.SkenarioSimulasi;
import com.financesim.repository.InvestasiRepository;

import java.math.BigDecimal;

public class InvestasiService {
    private final InvestasiRepository investasiRepository;
    private final SimulatorInvestasi simulator;

    public InvestasiService(InvestasiRepository investasiRepository) {
        this.investasiRepository = investasiRepository;
        this.simulator = new SimulatorInvestasi();
    }

    public boolean punyaProfilRisiko(Pengguna pengguna) {
        return pengguna != null && pengguna.getProfilRisiko() != null;
    }

    public boolean portofolioKosong(Pengguna pengguna) {
        return pengguna == null || pengguna.getPortofolio().isKosong();
    }

    public HasilKesesuaian periksaPembelian(Pengguna pengguna, AsetInvestasi aset, int jumlahUnit)
            throws InputTidakValidException, SaldoTidakCukupException, PembelianDitolakException {
        if (!punyaProfilRisiko(pengguna)) {
            throw new PembelianDitolakException(
                    "Profil risiko belum ditentukan. Silakan isi kuesioner profil risiko terlebih dahulu.");
        }
        if (aset == null) {
            throw new InputTidakValidException("Aset investasi wajib dipilih.");
        }
        BigDecimal totalBiaya = aset.hitungBiaya(jumlahUnit);
        pengguna.getAkunKeuangan().validasiSaldo(totalBiaya);

        ProfilRisiko profil = pengguna.getProfilRisiko();
        HasilKesesuaian kesesuaian = profil.cekKesesuaian(aset.getTingkatRisiko());
        if (kesesuaian == HasilKesesuaian.DITOLAK) {
            throw new PembelianDitolakException(
                    "Pembelian ditolak: profil risiko Anda (" + profil.getKategori() +
                    ") tidak diperbolehkan membeli aset berisiko " + aset.getTingkatRisiko() +
                    " (dua tingkat di atas profil risiko).");
        }
        return kesesuaian;
    }

    public KepemilikanAset beliAset(Pengguna pengguna, AsetInvestasi aset, int jumlahUnit)
            throws InputTidakValidException, SaldoTidakCukupException, PembelianDitolakException, PenyimpananException {
        periksaPembelian(pengguna, aset, jumlahUnit);
        BigDecimal totalBiaya = aset.hitungBiaya(jumlahUnit);
        pengguna.getAkunKeuangan().kurangiKas(totalBiaya);
        KepemilikanAset kepemilikan = pengguna.getPortofolio().tambahKepemilikan(aset, jumlahUnit);
        investasiRepository.simpanPembelian(pengguna.getIdPengguna(), pengguna.getAkunKeuangan(), kepemilikan);
        return kepemilikan;
    }

    public BigDecimal jualAset(Pengguna pengguna, KepemilikanAset kepemilikan)
            throws InputTidakValidException, PenyimpananException {
        if (kepemilikan == null) {
            throw new InputTidakValidException("Kepemilikan aset yang akan dijual wajib dipilih.");
        }
        BigDecimal modal = kepemilikan.getModalPembelian();
        BigDecimal nilaiJual = pengguna.getPortofolio().jual(kepemilikan);
        pengguna.getAkunKeuangan().tambahKas(nilaiJual);
        investasiRepository.simpanPenjualan(pengguna.getAkunKeuangan(), kepemilikan);
        return nilaiJual.subtract(modal);
    }

    public HasilSimulasi jalankanSimulasi(Pengguna pengguna, SkenarioSimulasi skenario, int jumlahPeriode)
            throws InputTidakValidException {
        return simulator.jalankan(pengguna.getPortofolio(), skenario, jumlahPeriode);
    }

    public void terapkanHasil(Pengguna pengguna, HasilSimulasi hasil) throws PenyimpananException {
        hasil.terapkan();
        pengguna.getPortofolio().catatHasil(hasil);
        investasiRepository.simpanHasil(pengguna.getIdPengguna(), hasil);
    }
}
