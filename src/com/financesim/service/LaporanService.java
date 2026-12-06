package com.financesim.service;

import com.financesim.enums.JenisKategori;
import com.financesim.model.Pengguna;
import com.financesim.model.Transaksi;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class LaporanService {
    public Map<String, BigDecimal> buatRingkasan(Pengguna pengguna) {
        BigDecimal totalPemasukan = BigDecimal.ZERO;
        BigDecimal totalPengeluaran = BigDecimal.ZERO;

        for (Transaksi t : pengguna.getAkunKeuangan().getDaftarTransaksi()) {
            if (t.getJenis() == JenisKategori.PEMASUKAN) {
                totalPemasukan = totalPemasukan.add(t.getNominal());
            } else {
                totalPengeluaran = totalPengeluaran.add(t.getNominal());
            }
        }

        BigDecimal saldoKas = pengguna.getAkunKeuangan().getSaldoKas();
        BigDecimal totalTabungan = pengguna.getAkunKeuangan().hitungTotalTabungan();
        BigDecimal nilaiInvestasi = pengguna.getPortofolio().hitungTotalNilai();
        BigDecimal kekayaanBersih = saldoKas.add(totalTabungan).add(nilaiInvestasi);

        Map<String, BigDecimal> ringkasan = new LinkedHashMap<>();
        ringkasan.put("totalPemasukan", totalPemasukan);
        ringkasan.put("totalPengeluaran", totalPengeluaran);
        ringkasan.put("totalTabungan", totalTabungan);
        ringkasan.put("saldoKas", saldoKas);
        ringkasan.put("nilaiInvestasi", nilaiInvestasi);
        ringkasan.put("kekayaanBersih", kekayaanBersih);
        return ringkasan;
    }
}
