package com.financesim.ui;

import com.financesim.enums.Peran;
import com.financesim.model.Pengguna;
import com.financesim.service.InvestasiService;
import com.financesim.service.KatalogService;
import com.financesim.service.KeuanganService;
import com.financesim.service.LaporanService;
import com.financesim.service.ProfilRisikoService;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainFrame extends JFrame {
    private final Pengguna user;
    private final Pengguna admin;
    private final LaporanService laporanService;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel areaKerja = new JPanel(cardLayout);
    private final JPanel sidebar = new JPanel();
    private final Map<String, JButton> tombolMenu = new LinkedHashMap<>();
    private String layarAktif = "DASHBOARD";

    private final JLabel lblDashSaldo = new JLabel("Rp0");
    private final JLabel lblDashTabungan = new JLabel("Rp0");
    private final JLabel lblDashInvestasi = new JLabel("Rp0");
    private final JLabel lblDashProfil = new JLabel("Belum Ditentukan");
    private final JLabel lblDashKekayaan = new JLabel("Rp0");
    private final JLabel lblDashJumlahAset = new JLabel("0 aset");

    private final PanelTransaksi panelTransaksi;
    private final PanelRiwayat panelRiwayat;
    private final PanelTabungan panelTabungan;
    private final PanelProfilRisiko panelProfilRisiko;
    private final PanelInvestasi panelInvestasi;
    private final PanelSimulasi panelSimulasi;
    private final PanelLaporan panelLaporan;
    private final PanelAdmin panelAdmin;

    public MainFrame(Pengguna user, Pengguna admin,
                     KeuanganService keuanganService,
                     ProfilRisikoService profilService,
                     InvestasiService investasiService,
                     KatalogService katalogService,
                     LaporanService laporanService) {
        this.user = user;
        this.admin = admin;
        this.laporanService = laporanService;

        setTitle("Personal Finance and Investment Simulator");
        setSize(1120, 720);
        setMinimumSize(new Dimension(960, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(FormatUtil.WARNA_LATAR);

        Runnable refreshAll = this::segarkanSemua;

        panelTransaksi = new PanelTransaksi(user, keuanganService, refreshAll);
        panelRiwayat = new PanelRiwayat(user, keuanganService);
        panelTabungan = new PanelTabungan(user, keuanganService, refreshAll);
        panelProfilRisiko = new PanelProfilRisiko(user, profilService, refreshAll);
        panelInvestasi = new PanelInvestasi(user, investasiService, katalogService, refreshAll,
                () -> tampilkanLayar("PROFIL"));
        panelSimulasi = new PanelSimulasi(user, investasiService, katalogService, refreshAll);
        panelLaporan = new PanelLaporan(user, laporanService);
        panelAdmin = new PanelAdmin(admin, katalogService, refreshAll);

        areaKerja.setBackground(FormatUtil.WARNA_LATAR);
        areaKerja.add(buatDashboard(), "DASHBOARD");
        areaKerja.add(panelTransaksi, "TRANSAKSI");
        areaKerja.add(panelRiwayat, "RIWAYAT");
        areaKerja.add(panelTabungan, "TABUNGAN");
        areaKerja.add(panelProfilRisiko, "PROFIL");
        areaKerja.add(panelInvestasi, "INVESTASI");
        areaKerja.add(panelSimulasi, "SIMULASI");
        areaKerja.add(panelLaporan, "LAPORAN");
        areaKerja.add(panelAdmin, "ADMIN");

        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(FormatUtil.WARNA_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(236, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 18, 14));

        add(sidebar, BorderLayout.WEST);
        add(areaKerja, BorderLayout.CENTER);

        pilihPeranAwal();
    }

    private JPanel buatDashboard() {
        JPanel p = new JPanel(new BorderLayout(16, 16));
        p.setBackground(FormatUtil.WARNA_LATAR);
        p.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel header = FormatUtil.buatHeaderHalaman(
                "Beranda Keuangan Pribadi",
                "Ringkasan kondisi kas, tabungan, portofolio investasi, dan profil risiko Anda",
                null
        );
        p.add(header, BorderLayout.NORTH);

        JPanel konten = new JPanel(new BorderLayout(16, 16));
        konten.setOpaque(false);

        // Grid 6 Kartu Ringkasan
        JPanel grid = new JPanel(new GridLayout(2, 3, 14, 14));
        grid.setOpaque(false);
        grid.add(FormatUtil.buatKartu("Saldo Kas Tersedia", lblDashSaldo, FormatUtil.WARNA_UTAMA));
        grid.add(FormatUtil.buatKartu("Total Tabungan", lblDashTabungan, FormatUtil.WARNA_AKSENT));
        grid.add(FormatUtil.buatKartu("Nilai Portofolio Investasi", lblDashInvestasi, FormatUtil.WARNA_PERINGATAN));
        grid.add(FormatUtil.buatKartu("Total Kekayaan Bersih", lblDashKekayaan, FormatUtil.WARNA_SUKSES));
        grid.add(FormatUtil.buatKartu("Profil Risiko Aktif", lblDashProfil, new Color(124, 58, 237)));
        grid.add(FormatUtil.buatKartu("Kepemilikan Aset", lblDashJumlahAset, new Color(14, 116, 144)));
        konten.add(grid, BorderLayout.NORTH);

        // Panel Aksi Cepat + Panduan Singkat
        JPanel panelBawah = new JPanel(new GridLayout(1, 2, 14, 14));
        panelBawah.setOpaque(false);

        JPanel kartuAksi = FormatUtil.buatPanelKartu("Aksi Cepat");
        kartuAksi.setLayout(new GridLayout(4, 1, 8, 10));
        JButton btnAksiTx = FormatUtil.buatTombolPrimer("Catat Pemasukan / Pengeluaran");
        JButton btnAksiTab = FormatUtil.buatTombolNetral("Kelola Tabungan & Target");
        JButton btnAksiProfil = FormatUtil.buatTombolNetral("Tentukan Profil Risiko (Kuesioner)");
        JButton btnAksiSim = FormatUtil.buatTombolSukses("Beli Aset & Jalankan Simulasi");

        btnAksiTx.addActionListener(e -> tampilkanLayar("TRANSAKSI"));
        btnAksiTab.addActionListener(e -> tampilkanLayar("TABUNGAN"));
        btnAksiProfil.addActionListener(e -> tampilkanLayar("PROFIL"));
        btnAksiSim.addActionListener(e -> tampilkanLayar("INVESTASI"));

        kartuAksi.add(btnAksiTx);
        kartuAksi.add(btnAksiTab);
        kartuAksi.add(btnAksiProfil);
        kartuAksi.add(btnAksiSim);

        JPanel kartuInfo = FormatUtil.buatPanelKartu("Alur Penggunaan Simulator");
        kartuInfo.setLayout(new BoxLayout(kartuInfo, BoxLayout.Y_AXIS));
        String[] langkah = {
            "1. Catat pemasukan terlebih dahulu agar saldo kas tersedia.",
            "2. Kelola pengeluaran dan target tabungan sesuai batas saldo.",
            "3. Isi kuesioner Profil Risiko sebelum membeli aset investasi.",
            "4. Beli aset di katalog sesuai tingkat risiko profil Anda.",
            "5. Jalankan Simulasi Investasi (1-12 bulan) dengan skenario Naik, Stabil, atau Turun.",
            "6. Pantau kekayaan bersih dan untung/rugi pada menu Laporan Keuangan."
        };
        for (String s : langkah) {
            JLabel l = new JLabel("<html><body style='width:310px'>" + s + "</body></html>");
            l.setFont(FormatUtil.FONT_BIASA);
            l.setForeground(FormatUtil.WARNA_TEKS_SEKUNDER);
            l.setAlignmentX(LEFT_ALIGNMENT);
            kartuInfo.add(l);
            kartuInfo.add(Box.createVerticalStrut(7));
        }

        panelBawah.add(kartuAksi);
        panelBawah.add(kartuInfo);

        JPanel bawahWrap = new JPanel(new BorderLayout());
        bawahWrap.setOpaque(false);
        bawahWrap.add(panelBawah, BorderLayout.NORTH);
        konten.add(bawahWrap, BorderLayout.CENTER);

        p.add(konten, BorderLayout.CENTER);
        return p;
    }

    private void pilihPeranAwal() {
        Object[] opsi = {"Masuk sebagai Pengguna", "Masuk sebagai Administrator"};
        int pilih = JOptionPane.showOptionDialog(
                this,
                "Selamat datang di Personal Finance and Investment Simulator.\n" +
                "Silakan pilih peran untuk mengakses aplikasi:\n\n" +
                "- Pengguna: Catat keuangan, tabungan, profil risiko, investasi & simulasi.\n" +
                "- Administrator: Kelola katalog aset investasi & parameter skenario simulasi.",
                "Pemilihan Peran - Finance Simulator",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opsi,
                opsi[0]
        );
        Peran peran = (pilih == 1) ? Peran.ADMINISTRATOR : Peran.PENGGUNA;
        bangunSidebar(peran);
        segarkanSemua();
        if (peran == Peran.ADMINISTRATOR) {
            tampilkanLayar("ADMIN");
        } else {
            tampilkanLayar("DASHBOARD");
        }
    }

    private void bangunSidebar(Peran peran) {
        sidebar.removeAll();
        tombolMenu.clear();

        JLabel appTitle = new JLabel("FINANCE SIM");
        appTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        appTitle.setForeground(Color.WHITE);
        appTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel roleLabel = new JLabel("Peran: " + (peran == Peran.PENGGUNA ? "Pengguna" : "Administrator"));
        roleLabel.setFont(FormatUtil.FONT_KECIL);
        roleLabel.setForeground(new Color(147, 197, 253));
        roleLabel.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(appTitle);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(roleLabel);
        sidebar.add(Box.createVerticalStrut(14));

        JPanel garis = new JPanel();
        garis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        garis.setPreferredSize(new Dimension(200, 1));
        garis.setBackground(new Color(51, 85, 133));
        garis.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(garis);
        sidebar.add(Box.createVerticalStrut(16));

        if (peran == Peran.PENGGUNA) {
            tambahTombolMenu("Beranda", "DASHBOARD");
            tambahTombolMenu("Catat Transaksi", "TRANSAKSI");
            tambahTombolMenu("Riwayat & Saldo", "RIWAYAT");
            tambahTombolMenu("Tabungan & Target", "TABUNGAN");
            tambahTombolMenu("Profil Risiko", "PROFIL");
            tambahTombolMenu("Katalog & Investasi", "INVESTASI");
            tambahTombolMenu("Simulasi Investasi", "SIMULASI");
            tambahTombolMenu("Laporan Keuangan", "LAPORAN");
        } else {
            tambahTombolMenu("Kelola Katalog & Skenario", "ADMIN");
        }

        sidebar.add(Box.createVerticalGlue());

        JButton btnGanti = buatTombolSidebar("Ganti Peran", null);
        btnGanti.setBackground(new Color(51, 65, 85));
        btnGanti.addActionListener(e -> pilihPeranAwal());
        sidebar.add(btnGanti);

        sidebar.revalidate();
        sidebar.repaint();
    }

    private void tambahTombolMenu(String label, String key) {
        JButton btn = buatTombolSidebar(label, key);
        btn.addActionListener(e -> tampilkanLayar(key));
        tombolMenu.put(key, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private JButton buatTombolSidebar(String teks, String key) {
        JButton btn = new JButton(teks);
        btn.setFont(FormatUtil.FONT_LABEL);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(208, 40));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setBackground(FormatUtil.WARNA_SIDEBAR_BTN);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 12));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (key == null || !key.equals(layarAktif)) {
                    btn.setBackground(FormatUtil.WARNA_SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (key == null) {
                    btn.setBackground(new Color(51, 65, 85));
                } else if (!key.equals(layarAktif)) {
                    btn.setBackground(FormatUtil.WARNA_SIDEBAR_BTN);
                }
            }
        });
        return btn;
    }

    private void perbaruiHighlightMenu() {
        for (Map.Entry<String, JButton> entry : tombolMenu.entrySet()) {
            JButton b = entry.getValue();
            if (entry.getKey().equals(layarAktif)) {
                b.setBackground(FormatUtil.WARNA_SIDEBAR_AKTIF);
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, Color.WHITE),
                        BorderFactory.createEmptyBorder(8, 10, 8, 12)
                ));
            } else {
                b.setBackground(FormatUtil.WARNA_SIDEBAR_BTN);
                b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 12));
            }
        }
    }

    private void tampilkanLayar(String key) {
        layarAktif = key;
        perbaruiHighlightMenu();
        segarkanSemua();
        cardLayout.show(areaKerja, key);
    }

    private void segarkanSemua() {
        Map<String, BigDecimal> r = laporanService.buatRingkasan(user);
        lblDashSaldo.setText(FormatUtil.rupiah(r.get("saldoKas")));
        lblDashTabungan.setText(FormatUtil.rupiah(r.get("totalTabungan")));
        lblDashInvestasi.setText(FormatUtil.rupiah(r.get("nilaiInvestasi")));
        lblDashKekayaan.setText(FormatUtil.rupiah(r.get("kekayaanBersih")));
        lblDashJumlahAset.setText(user.getPortofolio().getDaftarKepemilikan().size() + " posisi aset");

        if (user.getProfilRisiko() == null) {
            lblDashProfil.setText("Belum Ditentukan");
            lblDashProfil.setForeground(FormatUtil.WARNA_ERROR);
        } else {
            lblDashProfil.setText(user.getProfilRisiko().getKategori().name() +
                    " (Skor " + user.getProfilRisiko().getSkor() + ")");
            lblDashProfil.setForeground(FormatUtil.WARNA_SUKSES);
        }

        panelTransaksi.segarkan();
        panelRiwayat.segarkan();
        panelTabungan.segarkan();
        panelProfilRisiko.segarkan();
        panelInvestasi.segarkan();
        panelSimulasi.segarkan();
        panelLaporan.segarkan();
        panelAdmin.segarkan();
    }
}
