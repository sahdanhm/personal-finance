package com.financesim.model;

import com.financesim.exception.InputTidakValidException;
import com.financesim.exception.SaldoTidakCukupException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AkunKeuangan {
    private int idAkun;
    private BigDecimal saldoKas;
    private final List<Transaksi> daftarTransaksi;
    private final List<TargetTabungan> daftarTargetTabungan;

    public AkunKeuangan(int idAkun, BigDecimal saldoKas) {
        this.idAkun = idAkun;
        this.saldoKas = (saldoKas == null) ? BigDecimal.ZERO : saldoKas.setScale(0, RoundingMode.HALF_UP);
        this.daftarTransaksi = new ArrayList<>();
        this.daftarTargetTabungan = new ArrayList<>();
    }

    public void validasiSaldo(BigDecimal nominal) throws SaldoTidakCukupException {
        if (nominal.compareTo(saldoKas) > 0) {
            throw new SaldoTidakCukupException(
                    "Saldo kas tidak cukup. Saldo kas tersedia: Rp" + saldoKas.toPlainString());
        }
    }

    public void catatTransaksi(Transaksi transaksi) throws SaldoTidakCukupException, InputTidakValidException {
        if (transaksi == null) {
            throw new InputTidakValidException("Objek transaksi tidak boleh kosong.");
        }
        BigDecimal dampak = transaksi.hitungDampakSaldo();
        if (dampak.compareTo(BigDecimal.ZERO) < 0) {
            validasiSaldo(dampak.abs());
        }
        this.saldoKas = this.saldoKas.add(dampak).setScale(0, RoundingMode.HALF_UP);
        this.daftarTransaksi.add(transaksi);
    }

    public void kurangiKas(BigDecimal nominal) throws InputTidakValidException, SaldoTidakCukupException {
        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InputTidakValidException("Nominal pengurangan kas harus lebih dari nol.");
        }
        BigDecimal jumlah = nominal.setScale(0, RoundingMode.HALF_UP);
        validasiSaldo(jumlah);
        this.saldoKas = this.saldoKas.subtract(jumlah);
    }

    public void tambahKas(BigDecimal nominal) throws InputTidakValidException {
        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InputTidakValidException("Nominal penambahan kas harus lebih dari nol.");
        }
        this.saldoKas = this.saldoKas.add(nominal.setScale(0, RoundingMode.HALF_UP));
    }

    public void setorTabungan(TargetTabungan target, BigDecimal nominal)
            throws InputTidakValidException, SaldoTidakCukupException {
        if (target == null) {
            throw new InputTidakValidException("Target tabungan wajib dipilih.");
        }
        kurangiKas(nominal);
        target.setor(nominal);
    }

    public void tarikTabungan(TargetTabungan target, BigDecimal nominal)
            throws InputTidakValidException, SaldoTidakCukupException {
        if (target == null) {
            throw new InputTidakValidException("Target tabungan wajib dipilih.");
        }
        target.tarik(nominal);
        tambahKas(nominal);
    }

    public void tambahTargetTabungan(TargetTabungan target) {
        if (target != null) {
            this.daftarTargetTabungan.add(target);
        }
    }

    public void muatTransaksi(Transaksi transaksi) {
        if (transaksi != null) {
            this.daftarTransaksi.add(transaksi);
        }
    }

    public BigDecimal hitungTotalTabungan() {
        BigDecimal total = BigDecimal.ZERO;
        for (TargetTabungan t : daftarTargetTabungan) {
            total = total.add(t.getSaldoTabungan());
        }
        return total;
    }

    public int getIdAkun() {
        return idAkun;
    }

    public void setIdAkun(int idAkun) {
        this.idAkun = idAkun;
    }

    public BigDecimal getSaldoKas() {
        return saldoKas;
    }

    public List<Transaksi> getDaftarTransaksi() {
        return Collections.unmodifiableList(new ArrayList<>(daftarTransaksi));
    }

    public List<TargetTabungan> getDaftarTargetTabungan() {
        return Collections.unmodifiableList(new ArrayList<>(daftarTargetTabungan));
    }
}
