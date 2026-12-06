package com.financesim.model;

import com.financesim.enums.JenisKategori;
import com.financesim.exception.InputTidakValidException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public abstract class Transaksi {
    private int idTransaksi;
    private LocalDate tanggal;
    private BigDecimal nominal;
    private Kategori kategori;
    private String keterangan;

    public Transaksi(LocalDate tanggal, BigDecimal nominal, Kategori kategori, String keterangan)
            throws InputTidakValidException {
        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InputTidakValidException("Nominal transaksi harus lebih dari nol.");
        }
        if (kategori == null) {
            throw new InputTidakValidException("Kategori transaksi wajib dipilih.");
        }
        if (tanggal == null || tanggal.isAfter(LocalDate.now())) {
            throw new InputTidakValidException("Tanggal transaksi tidak boleh kosong atau di masa depan.");
        }
        this.tanggal = tanggal;
        this.nominal = nominal.setScale(0, RoundingMode.HALF_UP);
        this.kategori = kategori;
        this.keterangan = (keterangan == null) ? "" : keterangan.trim();
    }

    public abstract BigDecimal hitungDampakSaldo();

    public abstract JenisKategori getJenis();

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public BigDecimal getNominal() {
        return nominal;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public String getKeterangan() {
        return keterangan;
    }
}
