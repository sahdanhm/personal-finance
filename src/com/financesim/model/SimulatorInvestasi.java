package com.financesim.model;

import com.financesim.exception.InputTidakValidException;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class SimulatorInvestasi {
    public HasilSimulasi jalankan(Portofolio portofolio, SkenarioSimulasi skenario, int jumlahPeriode)
            throws InputTidakValidException {
        if (portofolio == null || portofolio.isKosong()) {
            throw new InputTidakValidException("Portofolio masih kosong. Beli aset terlebih dahulu sebelum simulasi.");
        }
        if (skenario == null) {
            throw new InputTidakValidException("Skenario simulasi wajib dipilih.");
        }
        if (jumlahPeriode < 1 || jumlahPeriode > 12) {
            throw new InputTidakValidException("Jumlah periode simulasi harus antara 1 sampai 12 bulan.");
        }

        BigDecimal nilaiAwal = portofolio.hitungTotalNilai();
        BigDecimal nilaiAkhirTotal = BigDecimal.ZERO;
        Map<KepemilikanAset, BigDecimal> nilaiAkhirPerAset = new LinkedHashMap<>();

        for (KepemilikanAset kepemilikan : portofolio.getDaftarKepemilikan()) {
            AsetInvestasi aset = kepemilikan.getAset();
            BigDecimal persentase = skenario.getPersentase(aset.getTingkatRisiko());
            BigDecimal nilai = kepemilikan.getNilaiSaatIni();

            for (int p = 0; p < jumlahPeriode; p++) {
                nilai = aset.hitungNilaiBaru(nilai, persentase);
            }

            nilaiAkhirPerAset.put(kepemilikan, nilai);
            nilaiAkhirTotal = nilaiAkhirTotal.add(nilai);
        }

        return new HasilSimulasi(skenario, jumlahPeriode, nilaiAwal, nilaiAkhirTotal, nilaiAkhirPerAset);
    }
}
