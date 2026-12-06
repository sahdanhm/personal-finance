package com.financesim.ui;

import com.financesim.exception.AplikasiKeuanganException;
import com.financesim.model.Pengguna;
import com.financesim.model.TargetTabungan;
import com.financesim.service.KeuanganService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class PanelTabungan extends JPanel {
    private final Pengguna pengguna;
    private final KeuanganService keuanganService;
    private final Runnable onDataBerubah;

    private final JLabel lblSaldo;
    private final JLabel lblBanner;
    private final DefaultTableModel tableModel;
    private final JTable tabel;
    private final JTextField tfNama, tfTarget, tfTenggat, tfNominalAksi;

    public PanelTabungan(Pengguna pengguna, KeuanganService keuanganService, Runnable onDataBerubah) {
        this.pengguna = pengguna;
        this.keuanganService = keuanganService;
        this.onDataBerubah = onDataBerubah;

        setLayout(new BorderLayout(12, 12));
        setBackground(FormatUtil.WARNA_LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        lblSaldo = FormatUtil.buatBadgeInfo("Saldo Kas: Rp0 | Total Tabungan: Rp0");
        JPanel header = FormatUtil.buatHeaderHalaman(
                "Tabungan dan Target Tabungan",
                "Buat target tabungan, setor dari saldo kas, atau tarik dana kembali ke kas",
                lblSaldo
        );

        lblBanner = FormatUtil.buatBannerPesan();
        JPanel top = new JPanel(new BorderLayout(8, 10));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(lblBanner, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Nama Target", "Nominal Target", "Saldo Tabungan", "Tenggat", "Progres", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(tableModel);
        FormatUtil.gayaTabel(tabel, 1, 2);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Progress bar renderer pada kolom Progres (index 4)
        tabel.getColumnModel().getColumn(4).setCellRenderer((table, value, isSelected, hasFocus, row, col) -> {
            double pct = (value instanceof Double) ? (Double) value : 0.0;
            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue((int) Math.min(100, Math.round(pct)));
            bar.setStringPainted(true);
            bar.setString(String.format("%.1f%%", pct));
            bar.setFont(FormatUtil.FONT_KECIL);
            bar.setForeground(pct >= 100.0 ? FormatUtil.WARNA_SUKSES : FormatUtil.WARNA_AKSENT);
            bar.setBackground(new Color(226, 232, 240));
            bar.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            return bar;
        });

        // Renderer status Tercapai / Berjalan pada kolom Status (index 5)
        tabel.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(FormatUtil.FONT_LABEL);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : FormatUtil.WARNA_TABEL_ZEBRA);
                } else {
                    c.setBackground(FormatUtil.WARNA_TABEL_PILIH);
                }
                c.setForeground("Tercapai".equals(String.valueOf(value))
                        ? FormatUtil.WARNA_SUKSES : FormatUtil.WARNA_AKSENT);
                return c;
            }
        });

        add(FormatUtil.bungkusScroll(tabel), BorderLayout.CENTER);

        // Dua kartu berdampingan di bawah
        JPanel panelBawah = new JPanel(new GridLayout(1, 2, 14, 14));
        panelBawah.setOpaque(false);

        // Kartu Kiri: Buat Target Baru
        JPanel formBaru = FormatUtil.buatPanelKartu("Buat Target Tabungan Baru");
        formBaru.setLayout(new GridBagLayout());
        GridBagConstraints g1 = new GridBagConstraints();
        g1.insets = new Insets(5, 6, 5, 6);
        g1.fill = GridBagConstraints.HORIZONTAL;
        g1.anchor = GridBagConstraints.WEST;

        tfNama = FormatUtil.buatTextField(16);
        tfTarget = FormatUtil.buatTextField(16);
        tfTenggat = FormatUtil.buatTextField(16);
        tfTenggat.setText(LocalDate.now().plusMonths(6).toString());
        JButton btnBuat = FormatUtil.buatTombolPrimer("Tambah Target");

        g1.gridx = 0; g1.gridy = 0; formBaru.add(FormatUtil.buatLabelForm("Nama Target"), g1);
        g1.gridx = 1; g1.weightx = 1.0; formBaru.add(tfNama, g1);

        g1.gridx = 0; g1.gridy = 1; g1.weightx = 0; formBaru.add(FormatUtil.buatLabelForm("Nominal Target (Rp)"), g1);
        g1.gridx = 1; g1.weightx = 1.0; formBaru.add(tfTarget, g1);

        g1.gridx = 0; g1.gridy = 2; g1.weightx = 0; formBaru.add(FormatUtil.buatLabelForm("Tenggat (YYYY-MM-DD)"), g1);
        g1.gridx = 1; g1.weightx = 1.0; formBaru.add(tfTenggat, g1);

        g1.gridx = 1; g1.gridy = 3; g1.fill = GridBagConstraints.NONE; formBaru.add(btnBuat, g1);

        // Kartu Kanan: Setor / Tarik
        JPanel formAksi = FormatUtil.buatPanelKartu("Setor / Tarik pada Target Terpilih");
        formAksi.setLayout(new GridBagLayout());
        GridBagConstraints g2 = new GridBagConstraints();
        g2.insets = new Insets(6, 6, 6, 6);
        g2.fill = GridBagConstraints.HORIZONTAL;
        g2.anchor = GridBagConstraints.WEST;

        tfNominalAksi = FormatUtil.buatTextField(16);
        JButton btnSetor = FormatUtil.buatTombolSukses("Setor dari Kas");
        JButton btnTarik = FormatUtil.buatTombolPrimer("Tarik ke Kas");

        g2.gridx = 0; g2.gridy = 0; g2.gridwidth = 2;
        formAksi.add(FormatUtil.buatHint("Klik satu baris target pada tabel di atas terlebih dahulu."), g2);
        g2.gridwidth = 1;

        g2.gridx = 0; g2.gridy = 1; formAksi.add(FormatUtil.buatLabelForm("Nominal (Rp)"), g2);
        g2.gridx = 1; g2.weightx = 1.0; formAksi.add(tfNominalAksi, g2);

        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombolPanel.setOpaque(false);
        tombolPanel.add(btnSetor);
        tombolPanel.add(btnTarik);
        g2.gridx = 1; g2.gridy = 2; g2.insets = new Insets(10, 2, 6, 6);
        formAksi.add(tombolPanel, g2);

        panelBawah.add(formBaru);
        panelBawah.add(formAksi);
        add(panelBawah, BorderLayout.SOUTH);

        btnBuat.addActionListener(e -> buatTarget());
        btnSetor.addActionListener(e -> prosesAksi(true));
        btnTarik.addActionListener(e -> prosesAksi(false));

        segarkan();
    }

    private void buatTarget() {
        try {
            BigDecimal nominal = FormatUtil.parseNominal(tfTarget.getText());
            LocalDate tenggat = LocalDate.parse(tfTenggat.getText().trim());
            keuanganService.buatTargetTabungan(pengguna, tfNama.getText(), nominal, tenggat);
            tfNama.setText("");
            tfTarget.setText("");
            FormatUtil.tampilkanSukses(lblBanner, "Target tabungan baru berhasil ditambahkan.");
            segarkan();
            onDataBerubah.run();
        } catch (NumberFormatException ex) {
            FormatUtil.tampilkanError(lblBanner, "Nominal target harus berupa angka yang valid.");
        } catch (DateTimeParseException ex) {
            FormatUtil.tampilkanError(lblBanner, "Format tenggat harus YYYY-MM-DD.");
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    private void prosesAksi(boolean isSetor) {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            FormatUtil.tampilkanError(lblBanner, "Pilih salah satu target tabungan pada tabel terlebih dahulu.");
            return;
        }
        try {
            TargetTabungan target = pengguna.getAkunKeuangan().getDaftarTargetTabungan().get(row);
            BigDecimal nominal = FormatUtil.parseNominal(tfNominalAksi.getText());
            if (isSetor) {
                keuanganService.setorTabungan(pengguna, target, nominal);
                String extra = target.isTercapai() ? " Selamat, target ini sudah TERCAPAI (100%)!" : "";
                FormatUtil.tampilkanSukses(lblBanner,
                        "Setoran " + FormatUtil.rupiah(nominal) + " ke '" + target.getNamaTarget() + "' berhasil." + extra);
            } else {
                keuanganService.tarikTabungan(pengguna, target, nominal);
                FormatUtil.tampilkanSukses(lblBanner,
                        "Penarikan " + FormatUtil.rupiah(nominal) + " dari '" + target.getNamaTarget() + "' berhasil.");
            }
            tfNominalAksi.setText("");
            segarkan();
            onDataBerubah.run();
        } catch (NumberFormatException ex) {
            FormatUtil.tampilkanError(lblBanner, "Nominal setor/tarik harus berupa angka.");
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    public void segarkan() {
        lblSaldo.setText("Saldo Kas: " + FormatUtil.rupiah(pengguna.getAkunKeuangan().getSaldoKas()) +
                "  |  Total Tabungan: " + FormatUtil.rupiah(pengguna.getAkunKeuangan().hitungTotalTabungan()));
        int selected = tabel.getSelectedRow();
        tableModel.setRowCount(0);
        List<TargetTabungan> list = pengguna.getAkunKeuangan().getDaftarTargetTabungan();
        for (TargetTabungan t : list) {
            tableModel.addRow(new Object[]{
                t.getNamaTarget(),
                FormatUtil.rupiah(t.getNominalTarget()),
                FormatUtil.rupiah(t.getSaldoTabungan()),
                t.getTenggat().toString(),
                t.hitungProgres(),
                t.isTercapai() ? "Tercapai" : "Berjalan"
            });
        }
        if (selected >= 0 && selected < tableModel.getRowCount()) {
            tabel.setRowSelectionInterval(selected, selected);
        }
    }
}
