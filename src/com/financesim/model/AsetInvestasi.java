package com.financesim.model;

import com.financesim.enums.TingkatRisiko;
import com.financesim.exception.InputTidakValidException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class AsetInvestasi {
    private int idAset;
    private String kodeAset;
    private String namaAset;
    private TingkatRisiko tingkatRisiko;
    private BigDecimal nilaiPerUnit;

    public AsetInvestasi(int idAset, String kodeAset, String namaAset,
                         TingkatRisiko tingkatRisiko, BigDecimal nilaiPerUnit) throws InputTidakValidException {
        if (kodeAset == null || kodeAset.trim().isEmpty()) {
            throw new InputTidakValidException("Kode aset tidak boleh kosong.");
        }
        if (namaAset == null || namaAset.trim().isEmpty()) {
            throw new InputTidakValidException("Nama aset tidak boleh kosong.");
        }
        if (tingkatRisiko == null) {
            throw new InputTidakValidException("Tingkat risiko aset wajib dipilih.");
        }
        if (nilaiPerUnit == null || nilaiPerUnit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InputTidakValidException("Nilai per unit aset harus lebih dari nol.");
        }
        this.idAset = idAset;
        this.kodeAset = kodeAset.trim().toUpperCase();
        this.namaAset = namaAset.trim();
        this.tingkatRisiko = tingkatRisiko;
        this.nilaiPerUnit = nilaiPerUnit.setScale(0, RoundingMode.HALF_UP);
    }

    public BigDecimal hitungBiaya(int jumlahUnit) throws InputTidakValidException {
        if (jumlahUnit <= 0) {
            throw new InputTidakValidException("Jumlah unit pembelian harus lebih dari nol.");
        }
        return nilaiPerUnit.multiply(BigDecimal.valueOf(jumlahUnit)).setScale(0, RoundingMode.HALF_UP);
    }

    protected BigDecimal hitungDenganFaktor(BigDecimal nilaiLama, BigDecimal persentase, BigDecimal faktor) {
        BigDecimal pengali = BigDecimal.ONE.add(persentase.multiply(faktor));
        BigDecimal nilaiBaru = nilaiLama.multiply(pengali).setScale(0, RoundingMode.HALF_UP);
        return nilaiBaru.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : nilaiBaru;
    }

    public abstract BigDecimal hitungNilaiBaru(BigDecimal nilaiLama, BigDecimal persentase);

    public abstract String getJenisAset();

    public int getIdAset() {
        return idAset;
    }

    public void setIdAset(int idAset) {
        this.idAset = idAset;
    }

    public String getKodeAset() {
        return kodeAset;
    }

    public void setKodeAset(String kodeAset) throws InputTidakValidException {
        if (kodeAset == null || kodeAset.trim().isEmpty()) {
            throw new InputTidakValidException("Kode aset tidak boleh kosong.");
        }
        this.kodeAset = kodeAset.trim().toUpperCase();
    }

    public String getNamaAset() {
        return namaAset;
    }

    public void setNamaAset(String namaAset) throws InputTidakValidException {
        if (namaAset == null || namaAset.trim().isEmpty()) {
            throw new InputTidakValidException("Nama aset tidak boleh kosong.");
        }
        this.namaAset = namaAset.trim();
    }

    public TingkatRisiko getTingkatRisiko() {
        return tingkatRisiko;
    }

    public void setTingkatRisiko(TingkatRisiko tingkatRisiko) throws InputTidakValidException {
        if (tingkatRisiko == null) {
            throw new InputTidakValidException("Tingkat risiko tidak boleh kosong.");
        }
        this.tingkatRisiko = tingkatRisiko;
    }

    public BigDecimal getNilaiPerUnit() {
        return nilaiPerUnit;
    }

    public void setNilaiPerUnit(BigDecimal nilaiPerUnit) throws InputTidakValidException {
        if (nilaiPerUnit == null || nilaiPerUnit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InputTidakValidException("Nilai per unit harus lebih dari nol.");
        }
        this.nilaiPerUnit = nilaiPerUnit.setScale(0, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return kodeAset + " - " + namaAset;
    }
}
