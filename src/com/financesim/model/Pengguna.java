package com.financesim.model;

import com.financesim.enums.Peran;

public class Pengguna {
    private int idPengguna;
    private String nama;
    private Peran peran;
    private AkunKeuangan akunKeuangan;
    private Portofolio portofolio;
    private ProfilRisiko profilRisiko;

    public Pengguna(int idPengguna, String nama, Peran peran,
                    AkunKeuangan akunKeuangan, Portofolio portofolio) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.peran = peran;
        this.akunKeuangan = akunKeuangan;
        this.portofolio = portofolio;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public String getNama() {
        return nama;
    }

    public Peran getPeran() {
        return peran;
    }

    public AkunKeuangan getAkunKeuangan() {
        return akunKeuangan;
    }

    public Portofolio getPortofolio() {
        return portofolio;
    }

    public ProfilRisiko getProfilRisiko() {
        return profilRisiko;
    }

    public void setProfilRisiko(ProfilRisiko profilRisiko) {
        this.profilRisiko = profilRisiko;
    }
}
