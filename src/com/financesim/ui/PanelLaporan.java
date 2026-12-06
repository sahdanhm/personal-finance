package com.financesim.ui;

import com.financesim.model.KepemilikanAset;
import com.financesim.model.Pengguna;
import com.financesim.service.LaporanService;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class PanelLaporan extends JPanel {
    private final Pengguna pengguna;
    private final LaporanService laporanService;

    private final JLabel lblPemasukan = new JLabel("Rp0");
    private final JLabel lblPengeluaran = new JLabel("Rp0");
    private final JLabel lblTabungan = new JLabel("Rp0");
    private final JLabel lblSaldoKas = new JLabel("Rp0");
    private final JLabel lblInvestasi = new JLabel("Rp0");
    private final JLabel lblKekayaan = new JLabel("Rp0");
    private final DefaultTableModel tableModel;

    public PanelLaporan(Pengguna pengguna, LaporanService laporanService) {
        this.pengguna = pengguna;
        this.laporanService = laporanService;

        setLayout(new BorderLayout(14, 14));
        setBackground(FormatUtil.WARNA_LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel header = FormatUtil.buatHeaderHalaman(
                "Ringkasan Portofolio dan Laporan Keuangan",
                "Kekayaan Bersih = Saldo Kas + Total Tabungan + Nilai Investasi Saat Ini",
                null
        );
        add(header, BorderLayout.NORTH);

        JPanel gridKartu = new JPanel(new GridLayout(2, 3, 12, 12));
        gridKartu.setOpaque(false);
        gridKartu.add(FormatUtil.buatKartu("Total Pemasukan", lblPemasukan, FormatUtil.WARNA_SUKSES));
        gridKartu.add(FormatUtil.buatKartu("Total Pengeluaran", lblPengeluaran, FormatUtil.WARNA_ERROR));
        gridKartu.add(FormatUtil.buatKartu("Total Tabungan", lblTabungan, FormatUtil.WARNA_AKSENT));
        gridKartu.add(FormatUtil.buatKartu("Saldo Kas", lblSaldoKas, FormatUtil.WARNA_UTAMA));
        gridKartu.add(FormatUtil.buatKartu("Nilai Investasi", lblInvestasi, FormatUtil.WARNA_PERINGATAN));
        gridKartu.add(FormatUtil.buatKartu("Kekayaan Bersih", lblKekayaan, FormatUtil.WARNA_SUKSES));

        tableModel = new DefaultTableModel(
                new String[]{"Kode", "Nama Aset", "Jenis", "Unit", "Modal Pembelian", "Nilai Saat Ini", "Untung / Rugi"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabel = new JTable(tableModel);
        FormatUtil.gayaTabel(tabel, 3, 4, 5);
        tabel.getColumnModel().getColumn(6).setCellRenderer(FormatUtil.buatRendererUntungRugi());

        JPanel panelTabel = FormatUtil.buatPanelKartu("Rincian Kepemilikan Aset Investasi");
        panelTabel.setLayout(new BorderLayout());
        panelTabel.add(FormatUtil.bungkusScroll(tabel), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(14, 14));
        center.setOpaque(false);
        center.add(gridKartu, BorderLayout.NORTH);
        center.add(panelTabel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        segarkan();
    }

    public void segarkan() {
        Map<String, BigDecimal> r = laporanService.buatRingkasan(pengguna);
        lblPemasukan.setText(FormatUtil.rupiah(r.get("totalPemasukan")));
        lblPengeluaran.setText(FormatUtil.rupiah(r.get("totalPengeluaran")));
        lblTabungan.setText(FormatUtil.rupiah(r.get("totalTabungan")));
        lblSaldoKas.setText(FormatUtil.rupiah(r.get("saldoKas")));
        lblInvestasi.setText(FormatUtil.rupiah(r.get("nilaiInvestasi")));
        lblKekayaan.setText(FormatUtil.rupiah(r.get("kekayaanBersih")));

        tableModel.setRowCount(0);
        for (KepemilikanAset k : pengguna.getPortofolio().getDaftarKepemilikan()) {
            tableModel.addRow(new Object[]{
                k.getAset().getKodeAset(),
                k.getAset().getNamaAset(),
                k.getAset().getJenisAset(),
                k.getJumlahUnit(),
                FormatUtil.rupiah(k.getModalPembelian()),
                FormatUtil.rupiah(k.getNilaiSaatIni()),
                FormatUtil.rupiah(k.hitungUntungRugi())
            });
        }
    }
}
