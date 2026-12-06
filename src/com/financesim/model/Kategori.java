package com.financesim.model;

import com.financesim.enums.JenisKategori;
import com.financesim.exception.InputTidakValidException;

public class Kategori {
    private int idKategori;
    private String namaKategori;
    private JenisKategori jenis;

    public Kategori(int idKategori, String namaKategori, JenisKategori jenis) throws InputTidakValidException {
        if (namaKategori == null || namaKategori.trim().isEmpty()) {
            throw new InputTidakValidException("Nama kategori tidak boleh kosong.");
        }
        if (jenis == null) {
            throw new InputTidakValidException("Jenis kategori wajib dipilih.");
        }
        this.idKategori = idKategori;
        this.namaKategori = namaKategori.trim();
        this.jenis = jenis;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public JenisKategori getJenis() {
        return jenis;
    }

    @Override
    public String toString() {
        return namaKategori;
    }
}
