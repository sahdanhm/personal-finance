package com.financesim.model;

import com.financesim.enums.JenisKategori;
import com.financesim.exception.InputTidakValidException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Pengeluaran extends Transaksi {
    public Pengeluaran(LocalDate tanggal, BigDecimal nominal, Kategori kategori, String keterangan)
            throws InputTidakValidException {
        super(tanggal, nominal, kategori, keterangan);
    }

    @Override
    public BigDecimal hitungDampakSaldo() {
        return getNominal().negate();
    }

    @Override
    public JenisKategori getJenis() {
        return JenisKategori.PENGELUARAN;
    }
}
