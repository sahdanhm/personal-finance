package com.financesim.ui;

import com.financesim.enums.JenisKategori;
import com.financesim.exception.AplikasiKeuanganException;
import com.financesim.model.Kategori;
import com.financesim.model.Pengguna;
import com.financesim.model.Transaksi;
import com.financesim.service.KeuanganService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class PanelRiwayat extends JPanel {
    private final Pengguna pengguna;
    private final KeuanganService keuanganService;

    private final JLabel lblSaldo;
    private final JLabel lblBanner;
    private final JTextField tfDari;
    private final JTextField tfSampai;
    private final JComboBox<Object> cbKategori;
    private final DefaultTableModel tableModel;

    public PanelRiwayat(Pengguna pengguna, KeuanganService keuanganService) {
        this.pengguna = pengguna;
        this.keuanganService = keuanganService;

        setLayout(new BorderLayout(12, 12));
        setBackground(FormatUtil.WARNA_LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        lblSaldo = FormatUtil.buatBadgeInfo("Saldo Kas: Rp0");
        JPanel header = FormatUtil.buatHeaderHalaman(
                "Riwayat Transaksi dan Saldo Kas",
                "Saring catatan pemasukan dan pengeluaran berdasarkan rentang tanggal atau kategori",
                lblSaldo
        );

        lblBanner = FormatUtil.buatBannerPesan();

        JPanel filterPanel = FormatUtil.buatPanelKartu(null);
        filterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));
        tfDari = FormatUtil.buatTextField(10);
        tfSampai = FormatUtil.buatTextField(10);
        cbKategori = FormatUtil.buatComboBox(null);
        JButton btnFilter = FormatUtil.buatTombolPrimer("Terapkan Filter");
        JButton btnReset = FormatUtil.buatTombolNetral("Reset");

        filterPanel.add(FormatUtil.buatLabelForm("Dari (YYYY-MM-DD):"));
        filterPanel.add(tfDari);
        filterPanel.add(FormatUtil.buatLabelForm("Sampai:"));
        filterPanel.add(tfSampai);
        filterPanel.add(FormatUtil.buatLabelForm("Kategori:"));
        filterPanel.add(cbKategori);
        filterPanel.add(btnFilter);
        filterPanel.add(btnReset);

        JPanel top = new JPanel(new BorderLayout(8, 10));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(lblBanner, BorderLayout.CENTER);
        top.add(filterPanel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Tanggal", "Jenis", "Kategori", "Nominal", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(tableModel);
        FormatUtil.gayaTabel(tabel, 3);

        // Warna hijau untuk PEMASUKAN dan merah untuk PENGELUARAN pada kolom Jenis & Nominal
        DefaultTableCellRenderer jenisRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                String jenis = String.valueOf(table.getValueAt(row, 1));
                setFont(FormatUtil.FONT_LABEL);
                setHorizontalAlignment(column == 3 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : FormatUtil.WARNA_TABEL_ZEBRA);
                } else {
                    c.setBackground(FormatUtil.WARNA_TABEL_PILIH);
                }
                c.setForeground(JenisKategori.PEMASUKAN.name().equals(jenis)
                        ? FormatUtil.WARNA_SUKSES : FormatUtil.WARNA_ERROR);
                return c;
            }
        };
        tabel.getColumnModel().getColumn(1).setCellRenderer(jenisRenderer);
        tabel.getColumnModel().getColumn(3).setCellRenderer(jenisRenderer);

        add(FormatUtil.bungkusScroll(tabel), BorderLayout.CENTER);

        btnFilter.addActionListener(e -> muatTabel());
        btnReset.addActionListener(e -> {
            tfDari.setText("");
            tfSampai.setText("");
            cbKategori.setSelectedIndex(0);
            lblBanner.setVisible(false);
            muatTabel();
        });

        segarkan();
    }

    public void segarkan() {
        lblSaldo.setText("Saldo Kas: " + FormatUtil.rupiah(pengguna.getAkunKeuangan().getSaldoKas()));
        Object selected = cbKategori.getSelectedItem();
        cbKategori.removeAllItems();
        cbKategori.addItem("Semua Kategori");
        try {
            for (Kategori k : keuanganService.getSemuaKategori()) {
                cbKategori.addItem(k);
            }
            if (selected != null) {
                cbKategori.setSelectedItem(selected);
            }
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
        muatTabel();
    }

    private void muatTabel() {
        tableModel.setRowCount(0);
        try {
            LocalDate dari = tfDari.getText().trim().isEmpty() ? null : LocalDate.parse(tfDari.getText().trim());
            LocalDate sampai = tfSampai.getText().trim().isEmpty() ? null : LocalDate.parse(tfSampai.getText().trim());
            Kategori kat = (cbKategori.getSelectedItem() instanceof Kategori)
                    ? (Kategori) cbKategori.getSelectedItem() : null;

            List<Transaksi> daftar = keuanganService.filterRiwayat(pengguna, dari, sampai, kat);
            for (Transaksi t : daftar) {
                String prefix = (t.getJenis() == JenisKategori.PEMASUKAN) ? "+" : "-";
                tableModel.addRow(new Object[]{
                    t.getTanggal().toString(),
                    t.getJenis().name(),
                    t.getKategori().getNamaKategori(),
                    prefix + FormatUtil.rupiah(t.getNominal()),
                    t.getKeterangan()
                });
            }
            lblBanner.setVisible(false);
        } catch (DateTimeParseException ex) {
            FormatUtil.tampilkanError(lblBanner, "Format tanggal filter tidak valid. Gunakan YYYY-MM-DD.");
        }
    }
}
