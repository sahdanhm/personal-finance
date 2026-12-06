package com.financesim.ui;

import com.financesim.enums.JenisKategori;
import com.financesim.exception.AplikasiKeuanganException;
import com.financesim.model.Kategori;
import com.financesim.model.Pengguna;
import com.financesim.service.KeuanganService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

public class PanelTransaksi extends JPanel {
    private final Pengguna pengguna;
    private final KeuanganService keuanganService;
    private final Runnable onDataBerubah;

    private final JLabel lblSaldo;
    private final JLabel lblBanner;

    private JComboBox<Kategori> cbKatMasuk;
    private JTextField tfNomMasuk, tfTglMasuk, tfKetMasuk;

    private JComboBox<Kategori> cbKatKeluar;
    private JTextField tfNomKeluar, tfTglKeluar, tfKetKeluar;

    public PanelTransaksi(Pengguna pengguna, KeuanganService keuanganService, Runnable onDataBerubah) {
        this.pengguna = pengguna;
        this.keuanganService = keuanganService;
        this.onDataBerubah = onDataBerubah;

        setLayout(new BorderLayout(12, 12));
        setBackground(FormatUtil.WARNA_LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        lblSaldo = FormatUtil.buatBadgeInfo("Saldo Kas: Rp0");
        JPanel header = FormatUtil.buatHeaderHalaman(
                "Catat Pemasukan dan Pengeluaran",
                "Setiap transaksi otomatis memperbarui saldo kas dan tersimpan ke basis data",
                lblSaldo
        );

        lblBanner = FormatUtil.buatBannerPesan();
        JPanel top = new JPanel(new BorderLayout(8, 10));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(lblBanner, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        FormatUtil.gayaTabbedPane(tabs);
        tabs.addTab("  Catat Pemasukan  ", buatForm(JenisKategori.PEMASUKAN));
        tabs.addTab("  Catat Pengeluaran  ", buatForm(JenisKategori.PENGELUARAN));
        add(tabs, BorderLayout.CENTER);

        segarkan();
    }

    private JPanel buatForm(JenisKategori jenis) {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 12);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        JTextField tfNominal = FormatUtil.buatTextField(24);
        JComboBox<Kategori> cbKategori = FormatUtil.buatComboBox(null);
        cbKategori.setPreferredSize(new Dimension(280, 34));
        JTextField tfTanggal = FormatUtil.buatTextField(24);
        tfTanggal.setText(LocalDate.now().toString());
        JTextField tfKeterangan = FormatUtil.buatTextField(24);

        JButton btnSimpan = (jenis == JenisKategori.PEMASUKAN)
                ? FormatUtil.buatTombolSukses("Simpan Pemasukan")
                : FormatUtil.buatTombolBahaya("Simpan Pengeluaran");
        JButton btnReset = FormatUtil.buatTombolNetral("Reset Form");

        if (jenis == JenisKategori.PEMASUKAN) {
            tfNomMasuk = tfNominal;
            cbKatMasuk = cbKategori;
            tfTglMasuk = tfTanggal;
            tfKetMasuk = tfKeterangan;
        } else {
            tfNomKeluar = tfNominal;
            cbKatKeluar = cbKategori;
            tfTglKeluar = tfTanggal;
            tfKetKeluar = tfKeterangan;
        }

        int row = 0;
        g.gridx = 0; g.gridy = row; g.gridwidth = 2;
        JLabel sub = new JLabel(jenis == JenisKategori.PEMASUKAN
                ? "Formulir Pencatatan Pemasukan Baru"
                : "Formulir Pencatatan Pengeluaran Baru (Maksimal sesuai Saldo Kas)");
        sub.setFont(FormatUtil.FONT_SUBJUDUL);
        sub.setForeground(jenis == JenisKategori.PEMASUKAN ? FormatUtil.WARNA_SUKSES : FormatUtil.WARNA_ERROR);
        form.add(sub, g);
        g.gridwidth = 1;

        row++;
        g.gridx = 0; g.gridy = row; form.add(FormatUtil.buatLabelForm("Nominal (Rp)"), g);
        g.gridx = 1; form.add(tfNominal, g);

        row++;
        g.gridx = 1; g.gridy = row;
        g.insets = new Insets(0, 8, 8, 12);
        form.add(FormatUtil.buatHint("Masukkan angka positif tanpa huruf, contoh: 5000000"), g);
        g.insets = new Insets(8, 8, 8, 12);

        row++;
        g.gridx = 0; g.gridy = row; form.add(FormatUtil.buatLabelForm("Kategori"), g);
        g.gridx = 1; form.add(cbKategori, g);

        row++;
        g.gridx = 0; g.gridy = row; form.add(FormatUtil.buatLabelForm("Tanggal"), g);
        g.gridx = 1; form.add(tfTanggal, g);

        row++;
        g.gridx = 1; g.gridy = row;
        g.insets = new Insets(0, 8, 8, 12);
        form.add(FormatUtil.buatHint("Format YYYY-MM-DD, tidak boleh melebihi tanggal hari ini"), g);
        g.insets = new Insets(8, 8, 8, 12);

        row++;
        g.gridx = 0; g.gridy = row; form.add(FormatUtil.buatLabelForm("Keterangan"), g);
        g.gridx = 1; form.add(tfKeterangan, g);

        row++;
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        aksi.setOpaque(false);
        aksi.add(btnSimpan);
        aksi.add(btnReset);
        g.gridx = 1; g.gridy = row;
        g.insets = new Insets(14, 4, 4, 12);
        form.add(aksi, g);

        btnSimpan.addActionListener(e -> simpan(jenis));
        btnReset.addActionListener(e -> {
            tfNominal.setText("");
            tfTanggal.setText(LocalDate.now().toString());
            tfKeterangan.setText("");
            lblBanner.setVisible(false);
        });

        JPanel anchor = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        anchor.setBackground(Color.WHITE);
        anchor.add(form);
        container.add(anchor, BorderLayout.NORTH);
        return container;
    }

    private void simpan(JenisKategori jenis) {
        try {
            JTextField tfNom = (jenis == JenisKategori.PEMASUKAN) ? tfNomMasuk : tfNomKeluar;
            JComboBox<Kategori> cbKat = (jenis == JenisKategori.PEMASUKAN) ? cbKatMasuk : cbKatKeluar;
            JTextField tfTgl = (jenis == JenisKategori.PEMASUKAN) ? tfTglMasuk : tfTglKeluar;
            JTextField tfKet = (jenis == JenisKategori.PEMASUKAN) ? tfKetMasuk : tfKetKeluar;

            BigDecimal nominal = FormatUtil.parseNominal(tfNom.getText());
            LocalDate tanggal = LocalDate.parse(tfTgl.getText().trim());
            Kategori kategori = (Kategori) cbKat.getSelectedItem();
            String ket = tfKet.getText();

            if (jenis == JenisKategori.PEMASUKAN) {
                keuanganService.catatPemasukan(pengguna, tanggal, nominal, kategori, ket);
                FormatUtil.tampilkanSukses(lblBanner,
                        "Pemasukan sebesar " + FormatUtil.rupiah(nominal) + " berhasil dicatat. " +
                        "Saldo kas sekarang: " + FormatUtil.rupiah(pengguna.getAkunKeuangan().getSaldoKas()));
            } else {
                keuanganService.catatPengeluaran(pengguna, tanggal, nominal, kategori, ket);
                FormatUtil.tampilkanSukses(lblBanner,
                        "Pengeluaran sebesar " + FormatUtil.rupiah(nominal) + " berhasil dicatat. " +
                        "Saldo kas tersisa: " + FormatUtil.rupiah(pengguna.getAkunKeuangan().getSaldoKas()));
            }

            tfNom.setText("");
            tfKet.setText("");
            segarkan();
            onDataBerubah.run();
        } catch (NumberFormatException ex) {
            FormatUtil.tampilkanError(lblBanner, "Nominal harus berupa angka yang valid.");
        } catch (DateTimeParseException ex) {
            FormatUtil.tampilkanError(lblBanner, "Format tanggal tidak valid. Gunakan format YYYY-MM-DD.");
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    public void segarkan() {
        lblSaldo.setText("Saldo Kas: " + FormatUtil.rupiah(pengguna.getAkunKeuangan().getSaldoKas()));
        try {
            Object selMasuk = cbKatMasuk.getSelectedItem();
            cbKatMasuk.removeAllItems();
            for (Kategori k : keuanganService.getKategoriByJenis(JenisKategori.PEMASUKAN)) {
                cbKatMasuk.addItem(k);
            }
            if (selMasuk != null) cbKatMasuk.setSelectedItem(selMasuk);

            Object selKeluar = cbKatKeluar.getSelectedItem();
            cbKatKeluar.removeAllItems();
            for (Kategori k : keuanganService.getKategoriByJenis(JenisKategori.PENGELUARAN)) {
                cbKatKeluar.addItem(k);
            }
            if (selKeluar != null) cbKatKeluar.setSelectedItem(selKeluar);
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }
}
