package com.financesim.ui;

import com.financesim.enums.JenisSkenario;
import com.financesim.enums.TingkatRisiko;
import com.financesim.exception.AplikasiKeuanganException;
import com.financesim.model.AsetInvestasi;
import com.financesim.model.Pengguna;
import com.financesim.model.SkenarioSimulasi;
import com.financesim.service.KatalogService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class PanelAdmin extends JPanel {
    private final Pengguna admin;
    private final KatalogService katalogService;
    private final Runnable onDataBerubah;

    private final JLabel lblBanner;
    private final DefaultTableModel modelAset;
    private final JTable tabelAset;
    private List<AsetInvestasi> daftarAset = new ArrayList<>();

    private final JTextField tfKode, tfNama, tfNilai;
    private final JComboBox<String> cbJenis;
    private final JComboBox<TingkatRisiko> cbRisiko;

    private final DefaultTableModel modelSkenario;
    private final JComboBox<JenisSkenario> cbSkenario;
    private final JComboBox<TingkatRisiko> cbRisikoSk;
    private final JTextField tfPersen;

    public PanelAdmin(Pengguna admin, KatalogService katalogService, Runnable onDataBerubah) {
        this.admin = admin;
        this.katalogService = katalogService;
        this.onDataBerubah = onDataBerubah;

        setLayout(new BorderLayout(12, 12));
        setBackground(FormatUtil.WARNA_LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel header = FormatUtil.buatHeaderHalaman(
                "Panel Administrator — Katalog Aset & Parameter Skenario",
                "Tambah, ubah, atau hapus katalog produk investasi serta atur persentase skenario simulasi (BR-10)",
                null
        );
        lblBanner = FormatUtil.buatBannerPesan();
        JPanel top = new JPanel(new BorderLayout(8, 10));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(lblBanner, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // Tab 1: Katalog Aset
        JPanel tabAset = new JPanel(new BorderLayout(10, 10));
        tabAset.setBackground(Color.WHITE);
        tabAset.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        modelAset = new DefaultTableModel(
                new String[]{"ID", "Kode", "Nama Aset", "Jenis", "Tingkat Risiko", "Nilai / Unit"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelAset = new JTable(modelAset);
        FormatUtil.gayaTabel(tabelAset, 0, 5);
        tabelAset.getColumnModel().getColumn(4).setCellRenderer(FormatUtil.buatRendererRisiko());
        tabelAset.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabAset.add(FormatUtil.bungkusScroll(tabelAset), BorderLayout.CENTER);

        JPanel formAset = FormatUtil.buatPanelKartu("Form Data Aset Investasi");
        formAset.setLayout(new GridBagLayout());
        GridBagConstraints ga = new GridBagConstraints();
        ga.insets = new Insets(6, 6, 6, 8);
        ga.fill = GridBagConstraints.HORIZONTAL;
        ga.anchor = GridBagConstraints.WEST;

        tfKode = FormatUtil.buatTextField(8);
        tfNama = FormatUtil.buatTextField(18);
        cbJenis = FormatUtil.buatComboBox(new String[]{"SAHAM", "REKSADANA", "OBLIGASI"});
        cbRisiko = FormatUtil.buatComboBox(TingkatRisiko.values());
        tfNilai = FormatUtil.buatTextField(12);

        JButton btnTambah = FormatUtil.buatTombolSukses("Tambah Aset");
        JButton btnUbah = FormatUtil.buatTombolPrimer("Ubah Terpilih");
        JButton btnHapus = FormatUtil.buatTombolBahaya("Hapus Terpilih");
        JButton btnBersih = FormatUtil.buatTombolNetral("Bersihkan");

        ga.gridx = 0; ga.gridy = 0; formAset.add(FormatUtil.buatLabelForm("Kode Aset"), ga);
        ga.gridx = 1; ga.weightx = 0.4; formAset.add(tfKode, ga);
        ga.gridx = 2; ga.weightx = 0; formAset.add(FormatUtil.buatLabelForm("Nama Aset"), ga);
        ga.gridx = 3; ga.weightx = 1.0; ga.gridwidth = 3; formAset.add(tfNama, ga);
        ga.gridwidth = 1;

        ga.gridx = 0; ga.gridy = 1; ga.weightx = 0; formAset.add(FormatUtil.buatLabelForm("Jenis"), ga);
        ga.gridx = 1; ga.weightx = 0.4; formAset.add(cbJenis, ga);
        ga.gridx = 2; ga.weightx = 0; formAset.add(FormatUtil.buatLabelForm("Tingkat Risiko"), ga);
        ga.gridx = 3; ga.weightx = 0.4; formAset.add(cbRisiko, ga);
        ga.gridx = 4; ga.weightx = 0; formAset.add(FormatUtil.buatLabelForm("Nilai / Unit (Rp)"), ga);
        ga.gridx = 5; ga.weightx = 0.5; formAset.add(tfNilai, ga);

        JPanel barTombolAset = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        barTombolAset.setOpaque(false);
        barTombolAset.add(btnTambah);
        barTombolAset.add(btnUbah);
        barTombolAset.add(btnHapus);
        barTombolAset.add(btnBersih);
        ga.gridx = 0; ga.gridy = 2; ga.gridwidth = 6; ga.insets = new Insets(10, 2, 2, 6);
        formAset.add(barTombolAset, ga);
        tabAset.add(formAset, BorderLayout.SOUTH);

        tabelAset.getSelectionModel().addListSelectionListener(e -> {
            int r = tabelAset.getSelectedRow();
            if (r >= 0 && r < daftarAset.size()) {
                AsetInvestasi a = daftarAset.get(r);
                tfKode.setText(a.getKodeAset());
                tfNama.setText(a.getNamaAset());
                cbJenis.setSelectedItem(a.getJenisAset());
                cbRisiko.setSelectedItem(a.getTingkatRisiko());
                tfNilai.setText(a.getNilaiPerUnit().toPlainString());
            }
        });

        btnTambah.addActionListener(e -> tambahAset());
        btnUbah.addActionListener(e -> ubahAset());
        btnHapus.addActionListener(e -> hapusAset());
        btnBersih.addActionListener(e -> {
            tabelAset.clearSelection();
            tfKode.setText("");
            tfNama.setText("");
            tfNilai.setText("");
            lblBanner.setVisible(false);
        });

        // Tab 2: Skenario Simulasi
        JPanel tabSkenario = new JPanel(new BorderLayout(10, 10));
        tabSkenario.setBackground(Color.WHITE);
        tabSkenario.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        modelSkenario = new DefaultTableModel(
                new String[]{"Skenario", "Risiko RENDAH (maks +/-2%)", "Risiko SEDANG (maks +/-5%)", "Risiko TINGGI (maks +/-15%)"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabelSkenario = new JTable(modelSkenario);
        FormatUtil.gayaTabel(tabelSkenario, 1, 2, 3);
        tabSkenario.add(FormatUtil.bungkusScroll(tabelSkenario), BorderLayout.CENTER);

        JPanel formSk = FormatUtil.buatPanelKartu("Ubah Persentase Skenario per Periode");
        formSk.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.anchor = GridBagConstraints.WEST;
        cbSkenario = FormatUtil.buatComboBox(JenisSkenario.values());
        cbRisikoSk = FormatUtil.buatComboBox(TingkatRisiko.values());
        tfPersen = FormatUtil.buatTextField(8);
        tfPersen.setText("0");
        JButton btnSimpanSk = FormatUtil.buatTombolPrimer("Simpan Persentase");

        g.gridx = 0; g.gridy = 0; formSk.add(FormatUtil.buatLabelForm("Skenario:"), g);
        g.gridx = 1; formSk.add(cbSkenario, g);
        g.gridx = 2; formSk.add(FormatUtil.buatLabelForm("Tingkat Risiko:"), g);
        g.gridx = 3; formSk.add(cbRisikoSk, g);
        g.gridx = 4; formSk.add(FormatUtil.buatLabelForm("Persentase (%):"), g);
        g.gridx = 5; formSk.add(tfPersen, g);
        g.gridx = 6; formSk.add(btnSimpanSk, g);

        g.gridx = 0; g.gridy = 1; g.gridwidth = 7;
        formSk.add(FormatUtil.buatHint("Masukkan angka persen (contoh: 10 untuk +10% atau -3 untuk -3%). Batas BR-06: Rendah +/-2%, Sedang +/-5%, Tinggi +/-15%."), g);
        tabSkenario.add(formSk, BorderLayout.SOUTH);

        btnSimpanSk.addActionListener(e -> simpanSkenario());

        JTabbedPane tabs = new JTabbedPane();
        FormatUtil.gayaTabbedPane(tabs);
        tabs.addTab("  Kelola Katalog Aset  ", tabAset);
        tabs.addTab("  Parameter Skenario Simulasi  ", tabSkenario);
        add(tabs, BorderLayout.CENTER);

        segarkan();
    }

    private void tambahAset() {
        try {
            BigDecimal nilai = FormatUtil.parseNominal(tfNilai.getText());
            katalogService.tambahAset(admin, tfKode.getText(), tfNama.getText(),
                    (String) cbJenis.getSelectedItem(), (TingkatRisiko) cbRisiko.getSelectedItem(), nilai);
            FormatUtil.tampilkanSukses(lblBanner, "Aset baru '" + tfKode.getText().trim().toUpperCase() + "' berhasil ditambahkan ke katalog.");
            tfKode.setText("");
            tfNama.setText("");
            tfNilai.setText("");
            segarkan();
            onDataBerubah.run();
        } catch (NumberFormatException ex) {
            FormatUtil.tampilkanError(lblBanner, "Nilai per unit harus berupa angka.");
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    private void ubahAset() {
        int r = tabelAset.getSelectedRow();
        if (r < 0) {
            FormatUtil.tampilkanError(lblBanner, "Pilih aset pada tabel yang ingin diubah.");
            return;
        }
        try {
            int id = daftarAset.get(r).getIdAset();
            BigDecimal nilai = FormatUtil.parseNominal(tfNilai.getText());
            katalogService.ubahAset(admin, id, tfKode.getText(), tfNama.getText(),
                    (String) cbJenis.getSelectedItem(), (TingkatRisiko) cbRisiko.getSelectedItem(), nilai);
            FormatUtil.tampilkanSukses(lblBanner, "Data aset berhasil diperbarui.");
            segarkan();
            onDataBerubah.run();
        } catch (NumberFormatException ex) {
            FormatUtil.tampilkanError(lblBanner, "Nilai per unit harus berupa angka.");
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    private void hapusAset() {
        int r = tabelAset.getSelectedRow();
        if (r < 0) {
            FormatUtil.tampilkanError(lblBanner, "Pilih aset pada tabel yang ingin dihapus.");
            return;
        }
        AsetInvestasi a = daftarAset.get(r);
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus aset '" + a.getKodeAset() + " - " + a.getNamaAset() + "' dari katalog?",
                "Konfirmasi Hapus Aset", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            katalogService.hapusAset(admin, a.getIdAset());
            FormatUtil.tampilkanSukses(lblBanner, "Aset '" + a.getKodeAset() + "' berhasil dihapus dari katalog.");
            tfKode.setText("");
            tfNama.setText("");
            tfNilai.setText("");
            segarkan();
            onDataBerubah.run();
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    private void simpanSkenario() {
        try {
            double persenAngka = Double.parseDouble(tfPersen.getText().trim());
            BigDecimal desimal = BigDecimal.valueOf(persenAngka / 100.0);
            katalogService.ubahPersentaseSkenario(admin,
                    (JenisSkenario) cbSkenario.getSelectedItem(),
                    (TingkatRisiko) cbRisikoSk.getSelectedItem(),
                    desimal);
            FormatUtil.tampilkanSukses(lblBanner, "Parameter skenario berhasil diperbarui.");
            segarkan();
        } catch (NumberFormatException ex) {
            FormatUtil.tampilkanError(lblBanner, "Persentase harus berupa angka.");
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    public void segarkan() {
        try {
            daftarAset = katalogService.daftarAset();
            modelAset.setRowCount(0);
            for (AsetInvestasi a : daftarAset) {
                modelAset.addRow(new Object[]{
                    a.getIdAset(), a.getKodeAset(), a.getNamaAset(),
                    a.getJenisAset(), a.getTingkatRisiko().name(), FormatUtil.rupiah(a.getNilaiPerUnit())
                });
            }

            Map<JenisSkenario, SkenarioSimulasi> map = katalogService.daftarSkenario();
            modelSkenario.setRowCount(0);
            for (JenisSkenario j : JenisSkenario.values()) {
                SkenarioSimulasi sk = map.get(j);
                modelSkenario.addRow(new Object[]{
                    j.name(),
                    formatPersen(sk.getPersentase(TingkatRisiko.RENDAH)),
                    formatPersen(sk.getPersentase(TingkatRisiko.SEDANG)),
                    formatPersen(sk.getPersentase(TingkatRisiko.TINGGI))
                });
            }
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    private String formatPersen(BigDecimal desimal) {
        double val = desimal.doubleValue() * 100.0;
        return String.format("%+.1f%%", val);
    }
}
