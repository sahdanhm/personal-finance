package com.financesim;

import com.financesim.enums.Peran;
import com.financesim.exception.AplikasiKeuanganException;
import com.financesim.model.Pengguna;
import com.financesim.repository.Database;
import com.financesim.repository.InvestasiRepository;
import com.financesim.repository.KatalogRepository;
import com.financesim.repository.KeuanganRepository;
import com.financesim.repository.PenggunaRepository;
import com.financesim.service.InvestasiService;
import com.financesim.service.KatalogService;
import com.financesim.service.KeuanganService;
import com.financesim.service.LaporanService;
import com.financesim.service.ProfilRisikoService;
import com.financesim.ui.FormatUtil;
import com.financesim.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        FormatUtil.terapkanTemaTerang();

        SwingUtilities.invokeLater(() -> {
            try {
                Database db = Database.getInstance();
                db.buatSkema();

                KatalogRepository katalogRepo = new KatalogRepository(db);
                KeuanganRepository keuanganRepo = new KeuanganRepository(db);
                InvestasiRepository investasiRepo = new InvestasiRepository(db, katalogRepo);
                PenggunaRepository penggunaRepo = new PenggunaRepository(db, keuanganRepo, investasiRepo);

                KeuanganService keuanganService = new KeuanganService(keuanganRepo);
                ProfilRisikoService profilService = new ProfilRisikoService(penggunaRepo);
                InvestasiService investasiService = new InvestasiService(investasiRepo);
                KatalogService katalogService = new KatalogService(katalogRepo);
                LaporanService laporanService = new LaporanService();

                Pengguna user = penggunaRepo.muatPenggunaByPeran(Peran.PENGGUNA);
                Pengguna admin = penggunaRepo.muatPenggunaByPeran(Peran.ADMINISTRATOR);

                MainFrame frame = new MainFrame(
                        user, admin,
                        keuanganService, profilService, investasiService, katalogService, laporanService
                );
                frame.setVisible(true);
            } catch (AplikasiKeuanganException ex) {
                JOptionPane.showMessageDialog(null,
                        "Gagal memulai aplikasi: " + ex.getMessage(),
                        "Kesalahan Inisialisasi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
