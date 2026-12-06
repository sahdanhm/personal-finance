package com.financesim.model;

import com.financesim.exception.InputTidakValidException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Portofolio {
    private int idPortofolio;
    private final List<KepemilikanAset> daftarKepemilikan;
    private final List<HasilSimulasi> riwayatSimulasi;

    public Portofolio(int idPortofolio) {
        this.idPortofolio = idPortofolio;
        this.daftarKepemilikan = new ArrayList<>();
        this.riwayatSimulasi = new ArrayList<>();
    }

    public KepemilikanAset tambahKepemilikan(AsetInvestasi aset, int jumlahUnit) throws InputTidakValidException {
        BigDecimal biaya = aset.hitungBiaya(jumlahUnit);
        for (KepemilikanAset k : daftarKepemilikan) {
            if (k.getAset().getIdAset() == aset.getIdAset()) {
                k.tambahUnit(jumlahUnit, biaya);
                return k;
            }
        }
        KepemilikanAset baru = new KepemilikanAset(aset, jumlahUnit);
        daftarKepemilikan.add(baru);
        return baru;
    }

    public void muatKepemilikan(KepemilikanAset kepemilikan) {
        if (kepemilikan != null) {
            daftarKepemilikan.add(kepemilikan);
        }
    }

    public BigDecimal jual(KepemilikanAset kepemilikan) throws InputTidakValidException {
        if (kepemilikan == null || !daftarKepemilikan.remove(kepemilikan)) {
            throw new InputTidakValidException("Kepemilikan aset tidak ditemukan di portofolio.");
        }
        return kepemilikan.getNilaiSaatIni();
    }

    public void catatHasil(HasilSimulasi hasil) {
        if (hasil != null) {
            riwayatSimulasi.add(hasil);
        }
    }

    public BigDecimal hitungTotalNilai() {
        BigDecimal total = BigDecimal.ZERO;
        for (KepemilikanAset k : daftarKepemilikan) {
            total = total.add(k.getNilaiSaatIni());
        }
        return total;
    }

    public BigDecimal hitungTotalModal() {
        BigDecimal total = BigDecimal.ZERO;
        for (KepemilikanAset k : daftarKepemilikan) {
            total = total.add(k.getModalPembelian());
        }
        return total;
    }

    public boolean isKosong() {
        return daftarKepemilikan.isEmpty();
    }

    public int getIdPortofolio() {
        return idPortofolio;
    }

    public void setIdPortofolio(int idPortofolio) {
        this.idPortofolio = idPortofolio;
    }

    public List<KepemilikanAset> getDaftarKepemilikan() {
        return Collections.unmodifiableList(new ArrayList<>(daftarKepemilikan));
    }

    public List<HasilSimulasi> getRiwayatSimulasi() {
        return Collections.unmodifiableList(new ArrayList<>(riwayatSimulasi));
    }
}
