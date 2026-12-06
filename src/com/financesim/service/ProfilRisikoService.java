package com.financesim.service;

import com.financesim.exception.InputTidakValidException;
import com.financesim.exception.PenyimpananException;
import com.financesim.model.Pengguna;
import com.financesim.model.ProfilRisiko;
import com.financesim.repository.PenggunaRepository;

public class ProfilRisikoService {
    private final PenggunaRepository penggunaRepository;

    public ProfilRisikoService(PenggunaRepository penggunaRepository) {
        this.penggunaRepository = penggunaRepository;
    }

    public int hitungSkor(int[] jawaban) throws InputTidakValidException {
        if (jawaban == null || jawaban.length != 5) {
            throw new InputTidakValidException("Kuesioner harus terdiri dari tepat 5 pertanyaan.");
        }
        int total = 0;
        for (int i = 0; i < jawaban.length; i++) {
            if (jawaban[i] < 1 || jawaban[i] > 3) {
                throw new InputTidakValidException(
                        "Jawaban pertanyaan ke-" + (i + 1) + " harus bernilai antara 1 sampai 3.");
            }
            total += jawaban[i];
        }
        return total;
    }

    public ProfilRisiko tentukanProfil(Pengguna pengguna, int[] jawaban)
            throws InputTidakValidException, PenyimpananException {
        int skor = hitungSkor(jawaban);
        ProfilRisiko profil = ProfilRisiko.tentukanDariSkor(skor);
        pengguna.setProfilRisiko(profil);
        penggunaRepository.simpanProfilRisiko(pengguna.getIdPengguna(), profil);
        return profil;
    }
}
