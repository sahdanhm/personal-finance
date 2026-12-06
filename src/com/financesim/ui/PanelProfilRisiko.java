package com.financesim.ui;

import com.financesim.exception.AplikasiKeuanganException;
import com.financesim.model.Pengguna;
import com.financesim.model.ProfilRisiko;
import com.financesim.service.ProfilRisikoService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;

public class PanelProfilRisiko extends JPanel {
    private final Pengguna pengguna;
    private final ProfilRisikoService profilService;
    private final Runnable onDataBerubah;

    private final JLabel lblStatusProfil;
    private final JLabel lblBanner;
    private final JRadioButton[][] pilihan = new JRadioButton[5][3];

    private static final String[][] PERTANYAAN = {
        {"1. Tujuan utama Anda berinvestasi?",
         "Menjaga keamanan modal (Skor 1)",
         "Pertumbuhan seimbang antara aman dan hasil (Skor 2)",
         "Pertumbuhan maksimal untuk jangka panjang (Skor 3)"},
        {"2. Berapa lama jangka waktu investasi Anda?",
         "Kurang dari 1 tahun (Skor 1)",
         "1 sampai 3 tahun (Skor 2)",
         "Lebih dari 3 tahun (Skor 3)"},
        {"3. Reaksi Anda jika nilai investasi turun 10% dalam sebulan?",
         "Segera menjual semua aset agar tidak rugi lebih dalam (Skor 1)",
         "Menahan dan menunggu pemulihan nilai (Skor 2)",
         "Menambah investasi karena harga sedang murah (Skor 3)"},
        {"4. Pengalaman Anda mengenal produk investasi?",
         "Pemula / belum berpengalaman (Skor 1)",
         "Cukup paham reksa dana & obligasi (Skor 2)",
         "Berpengalaman di saham & instrumen berisiko tinggi (Skor 3)"},
        {"5. Porsi dana bebas yang siap diinvestasikan?",
         "Kurang dari 10% penghasilan (Skor 1)",
         "10% sampai 25% penghasilan (Skor 2)",
         "Lebih dari 25% penghasilan (Skor 3)"}
    };

    public PanelProfilRisiko(Pengguna pengguna, ProfilRisikoService profilService, Runnable onDataBerubah) {
        this.pengguna = pengguna;
        this.profilService = profilService;
        this.onDataBerubah = onDataBerubah;

        setLayout(new BorderLayout(12, 12));
        setBackground(FormatUtil.WARNA_LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        lblStatusProfil = FormatUtil.buatBadgeInfo("Profil Risiko: Belum Ditentukan");
        JPanel header = FormatUtil.buatHeaderHalaman(
                "Kuesioner Profil Risiko Investasi",
                "Jawab 5 pertanyaan berikut (Skor 5-8: Konservatif | 9-11: Moderat | 12-15: Agresif)",
                lblStatusProfil
        );

        lblBanner = FormatUtil.buatBannerPesan();
        JPanel top = new JPanel(new BorderLayout(8, 10));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(lblBanner, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JPanel daftarSoal = new JPanel();
        daftarSoal.setLayout(new BoxLayout(daftarSoal, BoxLayout.Y_AXIS));
        daftarSoal.setBackground(FormatUtil.WARNA_LATAR);
        daftarSoal.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 8));

        for (int i = 0; i < 5; i++) {
            JPanel box = new JPanel(new GridLayout(4, 1, 0, 4));
            box.setBackground(Color.WHITE);
            box.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(FormatUtil.WARNA_BORDER),
                    BorderFactory.createEmptyBorder(12, 16, 12, 16)
            ));
            box.setAlignmentX(LEFT_ALIGNMENT);

            JLabel lblTanya = new JLabel(PERTANYAAN[i][0]);
            lblTanya.setFont(FormatUtil.FONT_SUBJUDUL);
            lblTanya.setForeground(FormatUtil.WARNA_UTAMA);
            box.add(lblTanya);

            ButtonGroup bg = new ButtonGroup();
            for (int j = 0; j < 3; j++) {
                pilihan[i][j] = new JRadioButton(PERTANYAAN[i][j + 1]);
                FormatUtil.gayaRadio(pilihan[i][j]);
                bg.add(pilihan[i][j]);
                box.add(pilihan[i][j]);
            }
            daftarSoal.add(box);
            if (i < 4) {
                daftarSoal.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scroll = new JScrollPane(daftarSoal);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(FormatUtil.WARNA_LATAR);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        footer.setOpaque(false);
        JButton btnHitung = FormatUtil.buatTombolPrimer("Hitung & Simpan Profil Risiko");
        btnHitung.addActionListener(e -> hitungProfil());
        footer.add(btnHitung);
        add(footer, BorderLayout.SOUTH);

        segarkan();
    }

    private void hitungProfil() {
        int[] jawaban = new int[5];
        for (int i = 0; i < 5; i++) {
            int nilai = 0;
            for (int j = 0; j < 3; j++) {
                if (pilihan[i][j].isSelected()) {
                    nilai = j + 1;
                }
            }
            jawaban[i] = nilai;
        }
        try {
            ProfilRisiko profil = profilService.tentukanProfil(pengguna, jawaban);
            FormatUtil.tampilkanSukses(lblBanner,
                    "Profil risiko Anda ditetapkan: " + profil.getKategori() +
                    " (Total Skor: " + profil.getSkor() + "). Anda sekarang dapat membeli aset investasi.");
            segarkan();
            onDataBerubah.run();
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    public void segarkan() {
        ProfilRisiko p = pengguna.getProfilRisiko();
        if (p == null) {
            lblStatusProfil.setText("Profil Risiko: Belum Ditentukan");
            lblStatusProfil.setForeground(FormatUtil.WARNA_ERROR);
        } else {
            lblStatusProfil.setText("Profil Risiko: " + p.getKategori() + " (Skor " + p.getSkor() + ")");
            lblStatusProfil.setForeground(FormatUtil.WARNA_SUKSES);
        }
    }
}
