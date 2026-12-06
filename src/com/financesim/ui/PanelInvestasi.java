package com.financesim.ui;

import com.financesim.enums.HasilKesesuaian;
import com.financesim.exception.AplikasiKeuanganException;
import com.financesim.model.AsetInvestasi;
import com.financesim.model.KepemilikanAset;
import com.financesim.model.Pengguna;
import com.financesim.service.InvestasiService;
import com.financesim.service.KatalogService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class PanelInvestasi extends JPanel {
    private final Pengguna pengguna;
    private final InvestasiService investasiService;
    private final KatalogService katalogService;
    private final Runnable onDataBerubah;
    private final Runnable onBukaProfilRisiko;

    private final JLabel lblInfo;
    private final JLabel lblBanner;

    private final DefaultTableModel modelKatalog;
    private final JTable tabelKatalog;
    private final JTextField tfUnit;
    private final JLabel lblEstimasi;
    private List<AsetInvestasi> daftarKatalog = new ArrayList<>();

    private final DefaultTableModel modelPortofolio;
    private final JTable tabelPortofolio;

    public PanelInvestasi(Pengguna pengguna, InvestasiService investasiService,
                          KatalogService katalogService, Runnable onDataBerubah,
                          Runnable onBukaProfilRisiko) {
        this.pengguna = pengguna;
        this.investasiService = investasiService;
        this.katalogService = katalogService;
        this.onDataBerubah = onDataBerubah;
        this.onBukaProfilRisiko = onBukaProfilRisiko;

        setLayout(new BorderLayout(12, 12));
        setBackground(FormatUtil.WARNA_LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        lblInfo = FormatUtil.buatBadgeInfo("Saldo Kas: Rp0 | Profil: Belum Ditentukan");
        JPanel header = FormatUtil.buatHeaderHalaman(
                "Katalog Aset, Pembelian, dan Penjualan Investasi",
                "Pilih aset sesuai profil risiko Anda atau jual kepemilikan aset dari portofolio",
                lblInfo
        );

        lblBanner = FormatUtil.buatBannerPesan();
        JPanel top = new JPanel(new BorderLayout(8, 10));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(lblBanner, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // Tab 1: Katalog & Beli
        JPanel tabBeli = new JPanel(new BorderLayout(10, 10));
        tabBeli.setBackground(Color.WHITE);
        tabBeli.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        modelKatalog = new DefaultTableModel(
                new String[]{"Kode", "Nama Aset", "Jenis", "Tingkat Risiko", "Nilai / Unit"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelKatalog = new JTable(modelKatalog);
        FormatUtil.gayaTabel(tabelKatalog, 4);
        tabelKatalog.getColumnModel().getColumn(3).setCellRenderer(FormatUtil.buatRendererRisiko());
        tabelKatalog.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabBeli.add(FormatUtil.bungkusScroll(tabelKatalog), BorderLayout.CENTER);

        JPanel panelBeli = FormatUtil.buatPanelKartu(null);
        panelBeli.setLayout(new BorderLayout(10, 0));

        JPanel kiriBeli = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        kiriBeli.setOpaque(false);
        tfUnit = FormatUtil.buatTextField(6);
        tfUnit.setText("1");
        lblEstimasi = new JLabel("Total Biaya: Rp0");
        lblEstimasi.setFont(FormatUtil.FONT_SUBJUDUL);
        lblEstimasi.setForeground(FormatUtil.WARNA_UTAMA);

        kiriBeli.add(FormatUtil.buatLabelForm("Jumlah Unit:"));
        kiriBeli.add(tfUnit);
        kiriBeli.add(lblEstimasi);

        JButton btnBeli = FormatUtil.buatTombolSukses("Beli Aset Terpilih");
        panelBeli.add(kiriBeli, BorderLayout.WEST);
        panelBeli.add(btnBeli, BorderLayout.EAST);
        tabBeli.add(panelBeli, BorderLayout.SOUTH);

        tabelKatalog.getSelectionModel().addListSelectionListener(e -> perbaruiEstimasi());
        tfUnit.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { perbaruiEstimasi(); }
            public void removeUpdate(DocumentEvent e) { perbaruiEstimasi(); }
            public void changedUpdate(DocumentEvent e) { perbaruiEstimasi(); }
        });
        btnBeli.addActionListener(e -> prosesBeli());

        // Tab 2: Portofolio & Jual
        JPanel tabJual = new JPanel(new BorderLayout(10, 10));
        tabJual.setBackground(Color.WHITE);
        tabJual.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        modelPortofolio = new DefaultTableModel(
                new String[]{"Kode", "Nama Aset", "Unit", "Modal Pembelian", "Nilai Saat Ini", "Untung / Rugi"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelPortofolio = new JTable(modelPortofolio);
        FormatUtil.gayaTabel(tabelPortofolio, 2, 3, 4);
        tabelPortofolio.getColumnModel().getColumn(5).setCellRenderer(FormatUtil.buatRendererUntungRugi());
        tabelPortofolio.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabJual.add(FormatUtil.bungkusScroll(tabelPortofolio), BorderLayout.CENTER);

        JPanel panelJual = FormatUtil.buatPanelKartu(null);
        panelJual.setLayout(new BorderLayout());
        panelJual.add(FormatUtil.buatHint("Pilih satu posisi aset pada tabel di atas untuk menjual seluruh unitnya."), BorderLayout.WEST);
        JButton btnJual = FormatUtil.buatTombolBahaya("Jual Seluruh Posisi Terpilih");
        panelJual.add(btnJual, BorderLayout.EAST);
        tabJual.add(panelJual, BorderLayout.SOUTH);
        btnJual.addActionListener(e -> prosesJual());

        JTabbedPane tabs = new JTabbedPane();
        FormatUtil.gayaTabbedPane(tabs);
        tabs.addTab("  Katalog & Beli Aset  ", tabBeli);
        tabs.addTab("  Portofolio Saya & Jual  ", tabJual);
        add(tabs, BorderLayout.CENTER);

        segarkan();
    }

    private void perbaruiEstimasi() {
        int row = tabelKatalog.getSelectedRow();
        if (row < 0 || row >= daftarKatalog.size()) {
            lblEstimasi.setText("Total Biaya: Rp0");
            return;
        }
        try {
            int unit = Integer.parseInt(tfUnit.getText().trim());
            if (unit > 0) {
                BigDecimal total = daftarKatalog.get(row).hitungBiaya(unit);
                lblEstimasi.setText("Total Biaya: " + FormatUtil.rupiah(total));
            } else {
                lblEstimasi.setText("Total Biaya: Rp0");
            }
        } catch (Exception ex) {
            lblEstimasi.setText("Total Biaya: -");
        }
    }

    private void prosesBeli() {
        if (!investasiService.punyaProfilRisiko(pengguna)) {
            int opsi = JOptionPane.showConfirmDialog(this,
                    "Profil risiko Anda belum ditentukan.\nApakah Anda ingin membuka kuesioner profil risiko sekarang?",
                    "Profil Risiko Diperlukan", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (opsi == JOptionPane.YES_OPTION) {
                onBukaProfilRisiko.run();
            }
            return;
        }

        int row = tabelKatalog.getSelectedRow();
        if (row < 0) {
            FormatUtil.tampilkanError(lblBanner, "Pilih salah satu aset dari tabel katalog terlebih dahulu.");
            return;
        }

        try {
            int unit = Integer.parseInt(tfUnit.getText().trim());
            AsetInvestasi aset = daftarKatalog.get(row);
            HasilKesesuaian kesesuaian = investasiService.periksaPembelian(pengguna, aset, unit);

            if (kesesuaian == HasilKesesuaian.PERINGATAN) {
                int konfirmasi = JOptionPane.showConfirmDialog(this,
                        "PERINGATAN RISIKO:\nAset '" + aset.getNamaAset() + "' memiliki tingkat risiko " +
                        aset.getTingkatRisiko() + " (satu tingkat di atas profil risiko Anda: " +
                        pengguna.getProfilRisiko().getKategori() + ").\n\nTetap lanjutkan pembelian " +
                        unit + " unit seharga " + FormatUtil.rupiah(aset.hitungBiaya(unit)) + "?",
                        "Konfirmasi Peringatan Risiko", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (konfirmasi != JOptionPane.YES_OPTION) {
                    FormatUtil.tampilkanPeringatan(lblBanner, "Pembelian dibatalkan oleh pengguna.");
                    return;
                }
            }

            investasiService.beliAset(pengguna, aset, unit);
            FormatUtil.tampilkanSukses(lblBanner,
                    "Berhasil membeli " + unit + " unit " + aset.getNamaAset() +
                    " senilai " + FormatUtil.rupiah(aset.hitungBiaya(unit)) + ".");
            segarkan();
            onDataBerubah.run();
        } catch (NumberFormatException ex) {
            FormatUtil.tampilkanError(lblBanner, "Jumlah unit harus berupa bilangan bulat positif.");
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    private void prosesJual() {
        int row = tabelPortofolio.getSelectedRow();
        if (row < 0) {
            FormatUtil.tampilkanError(lblBanner, "Pilih posisi aset pada tab Portofolio Saya terlebih dahulu.");
            return;
        }
        KepemilikanAset k = pengguna.getPortofolio().getDaftarKepemilikan().get(row);
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menjual seluruh posisi aset berikut?\n\n" +
                "Aset: " + k.getAset().getKodeAset() + " - " + k.getAset().getNamaAset() + "\n" +
                "Jumlah Unit: " + k.getJumlahUnit() + "\n" +
                "Nilai Jual Saat Ini: " + FormatUtil.rupiah(k.getNilaiSaatIni()) + "\n" +
                "Estimasi Untung/Rugi: " + FormatUtil.rupiah(k.hitungUntungRugi()),
                "Konfirmasi Penjualan Aset", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            BigDecimal untungRugi = investasiService.jualAset(pengguna, k);
            FormatUtil.tampilkanSukses(lblBanner,
                    "Aset " + k.getAset().getNamaAset() + " berhasil dijual. Untung/Rugi: " + FormatUtil.rupiah(untungRugi));
            segarkan();
            onDataBerubah.run();
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    public void segarkan() {
        String profil = (pengguna.getProfilRisiko() == null)
                ? "Belum Ditentukan"
                : pengguna.getProfilRisiko().getKategori().name();
        lblInfo.setText("Saldo Kas: " + FormatUtil.rupiah(pengguna.getAkunKeuangan().getSaldoKas()) +
                "  |  Profil: " + profil);

        int selKat = tabelKatalog.getSelectedRow();
        try {
            daftarKatalog = katalogService.daftarAset();
            modelKatalog.setRowCount(0);
            for (AsetInvestasi a : daftarKatalog) {
                modelKatalog.addRow(new Object[]{
                    a.getKodeAset(),
                    a.getNamaAset(),
                    a.getJenisAset(),
                    a.getTingkatRisiko().name(),
                    FormatUtil.rupiah(a.getNilaiPerUnit())
                });
            }
            if (selKat >= 0 && selKat < modelKatalog.getRowCount()) {
                tabelKatalog.setRowSelectionInterval(selKat, selKat);
            }
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }

        modelPortofolio.setRowCount(0);
        for (KepemilikanAset k : pengguna.getPortofolio().getDaftarKepemilikan()) {
            modelPortofolio.addRow(new Object[]{
                k.getAset().getKodeAset(),
                k.getAset().getNamaAset(),
                k.getJumlahUnit(),
                FormatUtil.rupiah(k.getModalPembelian()),
                FormatUtil.rupiah(k.getNilaiSaatIni()),
                FormatUtil.rupiah(k.hitungUntungRugi())
            });
        }
        perbaruiEstimasi();
    }
}
