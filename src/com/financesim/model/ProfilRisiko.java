package com.financesim.model;

import com.financesim.enums.HasilKesesuaian;
import com.financesim.enums.KategoriProfil;
import com.financesim.enums.TingkatRisiko;
import com.financesim.exception.InputTidakValidException;

public class ProfilRisiko {
    private int idProfil;
    private int skor;
    private KategoriProfil kategori;

    public ProfilRisiko(int idProfil, int skor, KategoriProfil kategori) {
        this.idProfil = idProfil;
        this.skor = skor;
        this.kategori = kategori;
    }

    public static ProfilRisiko tentukanDariSkor(int skor) throws InputTidakValidException {
        if (skor < 5 || skor > 15) {
            throw new InputTidakValidException("Skor profil risiko harus berada pada rentang 5 sampai 15.");
        }
        KategoriProfil kategori;
        if (skor <= 8) {
            kategori = KategoriProfil.KONSERVATIF;
        } else if (skor <= 11) {
            kategori = KategoriProfil.MODERAT;
        } else {
            kategori = KategoriProfil.AGRESIF;
        }
        return new ProfilRisiko(0, skor, kategori);
    }

    public HasilKesesuaian cekKesesuaian(TingkatRisiko risikoAset) {
        int selisih = risikoAset.getLevel() - kategori.getTingkatMaksimal().getLevel();
        if (selisih <= 0) {
            return HasilKesesuaian.SESUAI;
        } else if (selisih == 1) {
            return HasilKesesuaian.PERINGATAN;
        } else {
            return HasilKesesuaian.DITOLAK;
        }
    }

    public int getIdProfil() {
        return idProfil;
    }

    public void setIdProfil(int idProfil) {
        this.idProfil = idProfil;
    }

    public int getSkor() {
        return skor;
    }

    public KategoriProfil getKategori() {
        return kategori;
    }
}
