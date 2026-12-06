package com.financesim.ui;

import com.financesim.enums.JenisSkenario;
import com.financesim.exception.AplikasiKeuanganException;
import com.financesim.model.HasilSimulasi;
import com.financesim.model.KepemilikanAset;
import com.financesim.model.Pengguna;
import com.financesim.model.SkenarioSimulasi;
import com.financesim.service.InvestasiService;
import com.financesim.service.KatalogService;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class PanelSimulasi extends JPanel {
    private final Pengguna pengguna;
    private final InvestasiService investasiService;
    private final KatalogService katalogService;
    private final Runnable onDataBerubah;

    private final JLabel lblBanner;
    private final JComboBox<JenisSkenario> cbSkenario;
    private final JSpinner spPeriode;
    private final DefaultTableModel tableModel;
    private final JLabel lblNilaiAwal = new JLabel("Rp0");
    private final JLabel lblNilaiAkhir = new JLabel("Rp0");
    private final JLabel lblUntungRugi = new JLabel("Rp0");
    private final JButton btnTerapkan;
    private final JButton btnAbaikan;

    private HasilSimulasi hasilSementara;

    public PanelSimulasi(Pengguna pengguna, InvestasiService investasiService,
                         KatalogService katalogService, Runnable onDataBerubah) {
        this.pengguna = pengguna;
        this.investasiService = investasiService;
        this.katalogService = katalogService;
        this.onDataBerubah = onDataBerubah;

        setLayout(new BorderLayout(12, 12));
        setBackground(FormatUtil.WARNA_LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel header = FormatUtil.buatHeaderHalaman(
                "Simulasi Perubahan Nilai Investasi",
                "Proyeksikan dampak skenario Naik, Stabil, atau Turun selama 1 hingga 12 bulan tanpa langsung mengubah portofolio",
                null
        );
        lblBanner = FormatUtil.buatBannerPesan();

        JPanel kontrol = FormatUtil.buatPanelKartu(null);
        kontrol.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));
        cbSkenario = FormatUtil.buatComboBox(JenisSkenario.values());
        spPeriode = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
        FormatUtil.gayaSpinner(spPeriode);
        JButton btnJalankan = FormatUtil.buatTombolPrimer("Jalankan Simulasi");

        kontrol.add(FormatUtil.buatLabelForm("Skenario Pasar:"));
        kontrol.add(cbSkenario);
        kontrol.add(FormatUtil.buatLabelForm("Jumlah Periode (1-12 bulan):"));
        kontrol.add(spPeriode);
        kontrol.add(btnJalankan);

        JPanel top = new JPanel(new BorderLayout(8, 10));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(lblBanner, BorderLayout.CENTER);
        top.add(kontrol, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Kode", "Nama Aset", "Jenis", "Risiko", "Nilai Awal", "Nilai Proyeksi", "Untung / Rugi"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabel = new JTable(tableModel);
        FormatUtil.gayaTabel(tabel, 4, 5);
        tabel.getColumnModel().getColumn(3).setCellRenderer(FormatUtil.buatRendererRisiko());
        tabel.getColumnModel().getColumn(6).setCellRenderer(FormatUtil.buatRendererUntungRugi());
        add(FormatUtil.bungkusScroll(tabel), BorderLayout.CENTER);

        // Panel bawah: 3 kartu ringkasan proyeksi + tombol Terapkan / Abaikan
        JPanel bawah = new JPanel(new BorderLayout(10, 12));
        bawah.setOpaque(false);

        JPanel kartuRingkasan = new JPanel(new GridLayout(1, 3, 12, 0));
        kartuRingkasan.setOpaque(false);
        kartuRingkasan.add(FormatUtil.buatKartu("Total Nilai Awal", lblNilaiAwal, FormatUtil.WARNA_UTAMA));
        kartuRingkasan.add(FormatUtil.buatKartu("Total Nilai Proyeksi", lblNilaiAkhir, FormatUtil.WARNA_AKSENT));
        kartuRingkasan.add(FormatUtil.buatKartu("Proyeksi Untung / Rugi", lblUntungRugi, FormatUtil.WARNA_SUKSES));

        JPanel tombolBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tombolBar.setOpaque(false);
        btnAbaikan = FormatUtil.buatTombolNetral("Abaikan Hasil");
        btnTerapkan = FormatUtil.buatTombolSukses("Terapkan ke Portofolio");
        btnTerapkan.setEnabled(false);
        btnAbaikan.setEnabled(false);
        tombolBar.add(btnAbaikan);
        tombolBar.add(btnTerapkan);

        bawah.add(kartuRingkasan, BorderLayout.CENTER);
        bawah.add(tombolBar, BorderLayout.SOUTH);
        add(bawah, BorderLayout.SOUTH);

        btnJalankan.addActionListener(e -> jalankan());
        btnTerapkan.addActionListener(e -> terapkan());
        btnAbaikan.addActionListener(e -> abaikan());
    }

    private void jalankan() {
        try {
            if (investasiService.portofolioKosong(pengguna)) {
                FormatUtil.tampilkanPeringatan(lblBanner,
                        "Portofolio masih kosong. Silakan beli aset terlebih dahulu di menu Katalog & Investasi.");
                return;
            }
            JenisSkenario jenis = (JenisSkenario) cbSkenario.getSelectedItem();
            int periode = (Integer) spPeriode.getValue();
            SkenarioSimulasi skenario = katalogService.daftarSkenario().get(jenis);

            hasilSementara = investasiService.jalankanSimulasi(pengguna, skenario, periode);

            tableModel.setRowCount(0);
            for (Map.Entry<KepemilikanAset, BigDecimal> entry : hasilSementara.getNilaiAkhirPerAset().entrySet()) {
                KepemilikanAset k = entry.getKey();
                BigDecimal awal = k.getNilaiSaatIni();
                BigDecimal akhir = entry.getValue();
                tableModel.addRow(new Object[]{
                    k.getAset().getKodeAset(),
                    k.getAset().getNamaAset(),
                    k.getAset().getJenisAset(),
                    k.getAset().getTingkatRisiko().name(),
                    FormatUtil.rupiah(awal),
                    FormatUtil.rupiah(akhir),
                    FormatUtil.rupiah(akhir.subtract(awal))
                });
            }

            BigDecimal ur = hasilSementara.hitungUntungRugi();
            lblNilaiAwal.setText(FormatUtil.rupiah(hasilSementara.getNilaiAwal()));
            lblNilaiAkhir.setText(FormatUtil.rupiah(hasilSementara.getNilaiAkhir()));
            lblUntungRugi.setText(FormatUtil.rupiah(ur));
            lblUntungRugi.setForeground(ur.compareTo(BigDecimal.ZERO) < 0
                    ? FormatUtil.WARNA_ERROR
                    : (ur.compareTo(BigDecimal.ZERO) > 0 ? FormatUtil.WARNA_SUKSES : FormatUtil.WARNA_TEKS));

            btnTerapkan.setEnabled(true);
            btnAbaikan.setEnabled(true);
            FormatUtil.tampilkanSukses(lblBanner,
                    "Proyeksi simulasi " + jenis + " (" + periode + " bulan) selesai. Pilih 'Terapkan ke Portofolio' atau 'Abaikan Hasil'.");
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    private void terapkan() {
        if (hasilSementara == null) {
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Terapkan hasil simulasi ke portofolio Anda?\n\n" +
                "Nilai Awal: " + FormatUtil.rupiah(hasilSementara.getNilaiAwal()) + "\n" +
                "Nilai Baru: " + FormatUtil.rupiah(hasilSementara.getNilaiAkhir()) + "\n" +
                "Untung/Rugi: " + FormatUtil.rupiah(hasilSementara.hitungUntungRugi()),
                "Konfirmasi Terapkan Simulasi", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            investasiService.terapkanHasil(pengguna, hasilSementara);
            hasilSementara = null;
            btnTerapkan.setEnabled(false);
            btnAbaikan.setEnabled(false);
            FormatUtil.tampilkanSukses(lblBanner, "Hasil simulasi berhasil diterapkan ke portofolio dan disimpan ke riwayat.");
            onDataBerubah.run();
        } catch (AplikasiKeuanganException ex) {
            FormatUtil.tampilkanError(lblBanner, ex.getMessage());
        }
    }

    private void abaikan() {
        hasilSementara = null;
        tableModel.setRowCount(0);
        lblNilaiAwal.setText("Rp0");
        lblNilaiAkhir.setText("Rp0");
        lblUntungRugi.setText("Rp0");
        lblUntungRugi.setForeground(FormatUtil.WARNA_TEKS);
        btnTerapkan.setEnabled(false);
        btnAbaikan.setEnabled(false);
        FormatUtil.tampilkanPeringatan(lblBanner, "Hasil simulasi diabaikan. Nilai portofolio tidak berubah.");
    }

    public void segarkan() {
        if (hasilSementara == null) {
            tableModel.setRowCount(0);
            btnTerapkan.setEnabled(false);
            btnAbaikan.setEnabled(false);
        }
    }
}
