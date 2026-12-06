package com.financesim.model;

import com.financesim.exception.InputTidakValidException;
import com.financesim.exception.SaldoTidakCukupException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class TargetTabungan {
    private int idTarget;
    private String namaTarget;
    private BigDecimal nominalTarget;
    private LocalDate tenggat;
    private BigDecimal saldoTabungan;

    public TargetTabungan(String namaTarget, BigDecimal nominalTarget, LocalDate tenggat)
            throws InputTidakValidException {
        this(0, namaTarget, nominalTarget, tenggat, BigDecimal.ZERO);
    }

    public TargetTabungan(int idTarget, String namaTarget, BigDecimal nominalTarget,
                          LocalDate tenggat, BigDecimal saldoTabungan) throws InputTidakValidException {
        if (namaTarget == null || namaTarget.trim().isEmpty()) {
            throw new InputTidakValidException("Nama target tabungan tidak boleh kosong.");
        }
        if (nominalTarget == null || nominalTarget.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InputTidakValidException("Nominal target tabungan harus lebih dari nol.");
        }
        if (tenggat == null) {
            throw new InputTidakValidException("Tenggat target tabungan wajib diisi.");
        }
        this.idTarget = idTarget;
        this.namaTarget = namaTarget.trim();
        this.nominalTarget = nominalTarget.setScale(0, RoundingMode.HALF_UP);
        this.tenggat = tenggat;
        this.saldoTabungan = (saldoTabungan == null)
                ? BigDecimal.ZERO
                : saldoTabungan.setScale(0, RoundingMode.HALF_UP);
    }

    public void setor(BigDecimal nominal) throws InputTidakValidException {
        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InputTidakValidException("Nominal setoran tabungan harus lebih dari nol.");
        }
        this.saldoTabungan = this.saldoTabungan.add(nominal.setScale(0, RoundingMode.HALF_UP));
    }

    public void tarik(BigDecimal nominal) throws InputTidakValidException, SaldoTidakCukupException {
        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InputTidakValidException("Nominal penarikan tabungan harus lebih dari nol.");
        }
        BigDecimal jumlah = nominal.setScale(0, RoundingMode.HALF_UP);
        if (jumlah.compareTo(this.saldoTabungan) > 0) {
            throw new SaldoTidakCukupException(
                    "Saldo tabungan tidak cukup. Saldo tersedia pada target ini: Rp" + this.saldoTabungan.toPlainString());
        }
        this.saldoTabungan = this.saldoTabungan.subtract(jumlah);
    }

    public double hitungProgres() {
        return saldoTabungan
                .multiply(BigDecimal.valueOf(100))
                .divide(nominalTarget, 2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public boolean isTercapai() {
        return hitungProgres() >= 100.0;
    }

    public int getIdTarget() {
        return idTarget;
    }

    public void setIdTarget(int idTarget) {
        this.idTarget = idTarget;
    }

    public String getNamaTarget() {
        return namaTarget;
    }

    public BigDecimal getNominalTarget() {
        return nominalTarget;
    }

    public LocalDate getTenggat() {
        return tenggat;
    }

    public BigDecimal getSaldoTabungan() {
        return saldoTabungan;
    }

    @Override
    public String toString() {
        return namaTarget;
    }
}
