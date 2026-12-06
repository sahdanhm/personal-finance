package com.financesim.model;

import com.financesim.exception.InputTidakValidException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class KepemilikanAset {
    private int idKepemilikan;
    private final AsetInvestasi aset;
    private int jumlahUnit;
    private BigDecimal modalPembelian;
    private BigDecimal nilaiSaatIni;

    public KepemilikanAset(AsetInvestasi aset, int jumlahUnit) throws InputTidakValidException {
        if (aset == null) {
            throw new InputTidakValidException("Aset investasi tidak boleh kosong.");
        }
        BigDecimal biaya = aset.hitungBiaya(jumlahUnit);
        this.aset = aset;
        this.jumlahUnit = jumlahUnit;
        this.modalPembelian = biaya;
        this.nilaiSaatIni = biaya;
    }

    public KepemilikanAset(int idKepemilikan, AsetInvestasi aset, int jumlahUnit,
                           BigDecimal modalPembelian, BigDecimal nilaiSaatIni) {
        this.idKepemilikan = idKepemilikan;
        this.aset = aset;
        this.jumlahUnit = jumlahUnit;
        this.modalPembelian = modalPembelian.setScale(0, RoundingMode.HALF_UP);
        this.nilaiSaatIni = nilaiSaatIni.setScale(0, RoundingMode.HALF_UP);
    }

    public void tambahUnit(int tambahanUnit, BigDecimal biayaTambahan) throws InputTidakValidException {
        if (tambahanUnit <= 0) {
            throw new InputTidakValidException("Jumlah unit tambahan harus lebih dari nol.");
        }
        this.jumlahUnit += tambahanUnit;
        this.modalPembelian = this.modalPembelian.add(biayaTambahan).setScale(0, RoundingMode.HALF_UP);
        this.nilaiSaatIni = this.nilaiSaatIni.add(biayaTambahan).setScale(0, RoundingMode.HALF_UP);
    }

    public void perbaruiNilai(BigDecimal nilaiBaru) {
        if (nilaiBaru == null || nilaiBaru.compareTo(BigDecimal.ZERO) < 0) {
            this.nilaiSaatIni = BigDecimal.ZERO;
        } else {
            this.nilaiSaatIni = nilaiBaru.setScale(0, RoundingMode.HALF_UP);
        }
    }

    public BigDecimal hitungUntungRugi() {
        return nilaiSaatIni.subtract(modalPembelian);
    }

    public int getIdKepemilikan() {
        return idKepemilikan;
    }

    public void setIdKepemilikan(int idKepemilikan) {
        this.idKepemilikan = idKepemilikan;
    }

    public AsetInvestasi getAset() {
        return aset;
    }

    public int getJumlahUnit() {
        return jumlahUnit;
    }

    public BigDecimal getModalPembelian() {
        return modalPembelian;
    }

    public BigDecimal getNilaiSaatIni() {
        return nilaiSaatIni;
    }
}
