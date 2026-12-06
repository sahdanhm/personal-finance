package com.financesim.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class HasilSimulasi {
    private int idHasil;
    private final LocalDateTime tanggalSimulasi;
    private final SkenarioSimulasi skenario;
    private final int jumlahPeriode;
    private final BigDecimal nilaiAwal;
    private final BigDecimal nilaiAkhir;
    private final Map<KepemilikanAset, BigDecimal> nilaiAkhirPerAset;

    public HasilSimulasi(SkenarioSimulasi skenario, int jumlahPeriode,
                         BigDecimal nilaiAwal, BigDecimal nilaiAkhir,
                         Map<KepemilikanAset, BigDecimal> nilaiAkhirPerAset) {
        this.tanggalSimulasi = LocalDateTime.now();
        this.skenario = skenario;
        this.jumlahPeriode = jumlahPeriode;
        this.nilaiAwal = nilaiAwal;
        this.nilaiAkhir = nilaiAkhir;
        this.nilaiAkhirPerAset = new LinkedHashMap<>(nilaiAkhirPerAset);
    }

    public BigDecimal hitungUntungRugi() {
        return nilaiAkhir.subtract(nilaiAwal);
    }

    public void terapkan() {
        for (Map.Entry<KepemilikanAset, BigDecimal> entry : nilaiAkhirPerAset.entrySet()) {
            entry.getKey().perbaruiNilai(entry.getValue());
        }
    }

    public int getIdHasil() {
        return idHasil;
    }

    public void setIdHasil(int idHasil) {
        this.idHasil = idHasil;
    }

    public LocalDateTime getTanggalSimulasi() {
        return tanggalSimulasi;
    }

    public SkenarioSimulasi getSkenario() {
        return skenario;
    }

    public int getJumlahPeriode() {
        return jumlahPeriode;
    }

    public BigDecimal getNilaiAwal() {
        return nilaiAwal;
    }

    public BigDecimal getNilaiAkhir() {
        return nilaiAkhir;
    }

    public Map<KepemilikanAset, BigDecimal> getNilaiAkhirPerAset() {
        return Collections.unmodifiableMap(nilaiAkhirPerAset);
    }
}
