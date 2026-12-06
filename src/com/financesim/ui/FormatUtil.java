package com.financesim.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class FormatUtil {
    // Palet Warna Utama (Tema Terang Profesional)
    public static final Color WARNA_SIDEBAR = new Color(27, 54, 93);
    public static final Color WARNA_SIDEBAR_BTN = new Color(36, 70, 117);
    public static final Color WARNA_SIDEBAR_HOVER = new Color(45, 86, 140);
    public static final Color WARNA_SIDEBAR_AKTIF = new Color(37, 99, 235);

    public static final Color WARNA_UTAMA = new Color(30, 58, 95);
    public static final Color WARNA_AKSENT = new Color(37, 99, 235);
    public static final Color WARNA_SUKSES = new Color(22, 163, 74);
    public static final Color WARNA_SUKSES_BG = new Color(220, 252, 231);
    public static final Color WARNA_SUKSES_TEKS = new Color(22, 101, 52);

    public static final Color WARNA_ERROR = new Color(220, 38, 38);
    public static final Color WARNA_ERROR_BG = new Color(254, 226, 226);
    public static final Color WARNA_ERROR_TEKS = new Color(153, 27, 27);

    public static final Color WARNA_PERINGATAN = new Color(217, 119, 6);
    public static final Color WARNA_PERINGATAN_BG = new Color(254, 243, 199);
    public static final Color WARNA_PERINGATAN_TEKS = new Color(146, 64, 14);

    public static final Color WARNA_LATAR = new Color(241, 245, 249);
    public static final Color WARNA_KARTU = Color.WHITE;
    public static final Color WARNA_BORDER = new Color(203, 213, 225);
    public static final Color WARNA_TEKS = new Color(15, 23, 42);
    public static final Color WARNA_TEKS_SEKUNDER = new Color(71, 85, 105);
    public static final Color WARNA_NETRAL_BTN = new Color(226, 232, 240);

    public static final Color WARNA_TABEL_HEADER = new Color(226, 232, 240);
    public static final Color WARNA_TABEL_ZEBRA = new Color(248, 250, 252);
    public static final Color WARNA_TABEL_PILIH = new Color(219, 234, 254);

    // Skala Font Konsisten
    public static final Font FONT_JUDUL = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_SUBJUDUL = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_KARTU_NILAI = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_BIASA = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_KECIL = new Font("SansSerif", Font.PLAIN, 12);

    private static final DecimalFormat RUPIAH_FORMAT;

    static {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.forLanguageTag("id-ID"));
        sym.setGroupingSeparator('.');
        sym.setDecimalSeparator(',');
        RUPIAH_FORMAT = new DecimalFormat("#,##0", sym);
    }

    /**
     * Mengunci tampilan ke CrossPlatform Look & Feel (Light Mode penuh)
     * agar tidak terpengaruh tema gelap (Dark Mode) sistem operasi seperti Ubuntu GTK.
     */
    public static void terapkanTemaTerang() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        UIManager.put("Panel.background", WARNA_LATAR);
        UIManager.put("Panel.foreground", WARNA_TEKS);
        UIManager.put("Label.foreground", WARNA_TEKS);
        UIManager.put("Label.font", FONT_BIASA);

        UIManager.put("OptionPane.background", WARNA_KARTU);
        UIManager.put("OptionPane.messageForeground", WARNA_TEKS);
        UIManager.put("OptionPane.messageFont", FONT_BIASA);
        UIManager.put("OptionPane.buttonFont", FONT_LABEL);

        UIManager.put("Button.background", WARNA_NETRAL_BTN);
        UIManager.put("Button.foreground", WARNA_TEKS);
        UIManager.put("Button.font", FONT_LABEL);
        UIManager.put("Button.select", new Color(203, 213, 225));
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));

        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", WARNA_TEKS);
        UIManager.put("TextField.caretForeground", WARNA_TEKS);
        UIManager.put("TextField.font", FONT_BIASA);

        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", WARNA_TEKS);
        UIManager.put("ComboBox.selectionBackground", WARNA_TABEL_PILIH);
        UIManager.put("ComboBox.selectionForeground", WARNA_TEKS);
        UIManager.put("ComboBox.font", FONT_BIASA);

        UIManager.put("Spinner.background", Color.WHITE);
        UIManager.put("Spinner.foreground", WARNA_TEKS);
        UIManager.put("Spinner.font", FONT_BIASA);

        UIManager.put("RadioButton.background", Color.WHITE);
        UIManager.put("RadioButton.foreground", WARNA_TEKS);
        UIManager.put("RadioButton.font", FONT_BIASA);

        UIManager.put("TabbedPane.background", WARNA_TABEL_HEADER);
        UIManager.put("TabbedPane.foreground", WARNA_TEKS);
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("TabbedPane.contentAreaColor", Color.WHITE);
        UIManager.put("TabbedPane.light", WARNA_BORDER);
        UIManager.put("TabbedPane.highlight", WARNA_BORDER);
        UIManager.put("TabbedPane.shadow", WARNA_BORDER);
        UIManager.put("TabbedPane.darkShadow", WARNA_BORDER);
        UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0));
        UIManager.put("TabbedPane.tabInsets", new Insets(8, 16, 8, 16));
        UIManager.put("TabbedPane.font", FONT_LABEL);

        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", WARNA_TEKS);
        UIManager.put("Table.selectionBackground", WARNA_TABEL_PILIH);
        UIManager.put("Table.selectionForeground", WARNA_TEKS);
        UIManager.put("Table.gridColor", new Color(226, 232, 240));
        UIManager.put("Table.font", FONT_BIASA);
        UIManager.put("TableHeader.background", WARNA_TABEL_HEADER);
        UIManager.put("TableHeader.foreground", WARNA_TEKS);
        UIManager.put("TableHeader.font", FONT_LABEL);

        UIManager.put("ScrollPane.background", Color.WHITE);
        UIManager.put("Viewport.background", Color.WHITE);
        UIManager.put("TitledBorder.titleColor", WARNA_UTAMA);
        UIManager.put("TitledBorder.font", FONT_SUBJUDUL);
    }

    public static String rupiah(BigDecimal nilai) {
        if (nilai == null) {
            return "Rp0";
        }
        String tanda = nilai.compareTo(BigDecimal.ZERO) < 0 ? "-Rp" : "Rp";
        return tanda + RUPIAH_FORMAT.format(nilai.abs());
    }

    public static BigDecimal parseNominal(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        String bersih = teks.trim().replace(".", "").replace(",", "").replace("Rp", "").replace(" ", "");
        return new BigDecimal(bersih);
    }

    public static JPanel buatHeaderHalaman(String judul, String subjudul, JComponent kanan) {
        JPanel header = new JPanel(new BorderLayout(12, 4));
        header.setOpaque(false);

        JPanel kiri = new JPanel();
        kiri.setLayout(new javax.swing.BoxLayout(kiri, javax.swing.BoxLayout.Y_AXIS));
        kiri.setOpaque(false);

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(FONT_JUDUL);
        lblJudul.setForeground(WARNA_TEKS);
        kiri.add(lblJudul);

        if (subjudul != null && !subjudul.isEmpty()) {
            JLabel lblSub = new JLabel(subjudul);
            lblSub.setFont(FONT_KECIL);
            lblSub.setForeground(WARNA_TEKS_SEKUNDER);
            kiri.add(lblSub);
        }

        header.add(kiri, BorderLayout.WEST);
        if (kanan != null) {
            JPanel kananWrap = new JPanel(new BorderLayout());
            kananWrap.setOpaque(false);
            kananWrap.add(kanan, BorderLayout.CENTER);
            header.add(kananWrap, BorderLayout.EAST);
        }
        return header;
    }

    public static JLabel buatBadgeInfo(String teksAwal) {
        JLabel lbl = new JLabel(teksAwal);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(WARNA_UTAMA);
        lbl.setBackground(Color.WHITE);
        lbl.setOpaque(true);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WARNA_BORDER),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));
        return lbl;
    }

    public static JLabel buatBannerPesan() {
        JLabel lbl = new JLabel(" ");
        lbl.setFont(FONT_LABEL);
        lbl.setOpaque(true);
        lbl.setVisible(false);
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        return lbl;
    }

    public static void tampilkanSukses(JLabel banner, String pesan) {
        banner.setText("BERHASIL: " + pesan);
        banner.setBackground(WARNA_SUKSES_BG);
        banner.setForeground(WARNA_SUKSES_TEKS);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, WARNA_SUKSES),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(134, 239, 172)),
                        BorderFactory.createEmptyBorder(9, 12, 9, 12)
                )
        ));
        banner.setVisible(true);
    }

    public static void tampilkanError(JLabel banner, String pesan) {
        banner.setText("KESALAHAN: " + pesan);
        banner.setBackground(WARNA_ERROR_BG);
        banner.setForeground(WARNA_ERROR_TEKS);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, WARNA_ERROR),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(252, 165, 165)),
                        BorderFactory.createEmptyBorder(9, 12, 9, 12)
                )
        ));
        banner.setVisible(true);
    }

    public static void tampilkanPeringatan(JLabel banner, String pesan) {
        banner.setText("PERINGATAN: " + pesan);
        banner.setBackground(WARNA_PERINGATAN_BG);
        banner.setForeground(WARNA_PERINGATAN_TEKS);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, WARNA_PERINGATAN),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(252, 211, 77)),
                        BorderFactory.createEmptyBorder(9, 12, 9, 12)
                )
        ));
        banner.setVisible(true);
    }

    public static JPanel buatKartu(String judul, JLabel lblNilai, Color warnaGaris) {
        JPanel kartu = new JPanel(new BorderLayout(4, 8));
        kartu.setBackground(WARNA_KARTU);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, warnaGaris),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(WARNA_BORDER),
                        BorderFactory.createEmptyBorder(14, 16, 14, 16)
                )
        ));
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(FONT_KECIL);
        lblJudul.setForeground(WARNA_TEKS_SEKUNDER);

        lblNilai.setFont(FONT_KARTU_NILAI);
        lblNilai.setForeground(WARNA_TEKS);

        kartu.add(lblJudul, BorderLayout.NORTH);
        kartu.add(lblNilai, BorderLayout.CENTER);
        return kartu;
    }

    public static JPanel buatPanelKartu(String judulOpsional) {
        JPanel p = new JPanel();
        p.setBackground(WARNA_KARTU);
        if (judulOpsional != null && !judulOpsional.isEmpty()) {
            TitledBorder tb = BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(WARNA_BORDER),
                    " " + judulOpsional + " ",
                    TitledBorder.LEFT,
                    TitledBorder.TOP,
                    FONT_SUBJUDUL,
                    WARNA_UTAMA
            );
            p.setBorder(BorderFactory.createCompoundBorder(
                    tb,
                    BorderFactory.createEmptyBorder(10, 12, 12, 12)
            ));
        } else {
            p.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(WARNA_BORDER),
                    BorderFactory.createEmptyBorder(14, 16, 14, 16)
            ));
        }
        return p;
    }

    public static JButton buatTombol(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks);
        btn.setFont(FONT_LABEL);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Border borderNormal = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker(), 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        );
        btn.setBorder(borderNormal);

        Color hoverBg = bg.equals(WARNA_NETRAL_BTN) ? new Color(203, 213, 225) : bg.darker();
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(hoverBg);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    public static JButton buatTombolPrimer(String teks) {
        return buatTombol(teks, WARNA_AKSENT, Color.WHITE);
    }

    public static JButton buatTombolSukses(String teks) {
        return buatTombol(teks, WARNA_SUKSES, Color.WHITE);
    }

    public static JButton buatTombolBahaya(String teks) {
        return buatTombol(teks, WARNA_ERROR, Color.WHITE);
    }

    public static JButton buatTombolNetral(String teks) {
        return buatTombol(teks, WARNA_NETRAL_BTN, WARNA_TEKS);
    }

    public static JTextField buatTextField(int kolom) {
        JTextField tf = new JTextField(kolom);
        tf.setFont(FONT_BIASA);
        tf.setBackground(Color.WHITE);
        tf.setForeground(WARNA_TEKS);
        tf.setCaretColor(WARNA_TEKS);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WARNA_BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        tf.setPreferredSize(new Dimension(tf.getPreferredSize().width, 34));
        return tf;
    }

    public static <T> JComboBox<T> buatComboBox(T[] items) {
        JComboBox<T> cb = (items == null) ? new JComboBox<>() : new JComboBox<>(items);
        cb.setFont(FONT_BIASA);
        cb.setBackground(Color.WHITE);
        cb.setForeground(WARNA_TEKS);
        cb.setPreferredSize(new Dimension(Math.max(cb.getPreferredSize().width, 140), 34));
        return cb;
    }

    public static JLabel buatLabelForm(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(WARNA_TEKS);
        return lbl;
    }

    public static JLabel buatHint(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(FONT_KECIL);
        lbl.setForeground(WARNA_TEKS_SEKUNDER);
        return lbl;
    }

    public static void gayaSpinner(JSpinner spinner) {
        spinner.setFont(FONT_BIASA);
        spinner.setPreferredSize(new Dimension(80, 34));
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
            tf.setBackground(Color.WHITE);
            tf.setForeground(WARNA_TEKS);
            tf.setFont(FONT_BIASA);
        }
    }

    public static void gayaTabbedPane(JTabbedPane tabs) {
        tabs.setFont(FONT_LABEL);
        tabs.setBackground(WARNA_LATAR);
        tabs.setForeground(WARNA_TEKS);
        tabs.setOpaque(false);
    }

    public static void gayaRadio(JRadioButton rb) {
        rb.setFont(FONT_BIASA);
        rb.setBackground(Color.WHITE);
        rb.setForeground(WARNA_TEKS);
        rb.setFocusPainted(false);
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static JScrollPane bungkusScroll(Component comp) {
        JScrollPane sp = new JScrollPane(comp);
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBorder(BorderFactory.createLineBorder(WARNA_BORDER));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    public static void gayaTabel(JTable tabel, int... kolomRataKanan) {
        tabel.setFont(FONT_BIASA);
        tabel.setForeground(WARNA_TEKS);
        tabel.setBackground(Color.WHITE);
        tabel.setSelectionBackground(WARNA_TABEL_PILIH);
        tabel.setSelectionForeground(WARNA_TEKS);
        tabel.setRowHeight(30);
        tabel.setShowHorizontalLines(true);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(new Color(226, 232, 240));
        tabel.setIntercellSpacing(new Dimension(8, 1));
        tabel.setFillsViewportHeight(true);

        JTableHeader header = tabel.getTableHeader();
        header.setFont(FONT_LABEL);
        header.setBackground(WARNA_TABEL_HEADER);
        header.setForeground(WARNA_TEKS);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : WARNA_TABEL_ZEBRA);
                    c.setForeground(WARNA_TEKS);
                } else {
                    c.setBackground(WARNA_TABEL_PILIH);
                    c.setForeground(WARNA_TEKS);
                }
                setHorizontalAlignment(SwingConstants.LEFT);
                return c;
            }
        };
        tabel.setDefaultRenderer(Object.class, defaultRenderer);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : WARNA_TABEL_ZEBRA);
                    c.setForeground(WARNA_TEKS);
                } else {
                    c.setBackground(WARNA_TABEL_PILIH);
                    c.setForeground(WARNA_TEKS);
                }
                setHorizontalAlignment(SwingConstants.RIGHT);
                return c;
            }
        };

        for (int col : kolomRataKanan) {
            if (col >= 0 && col < tabel.getColumnCount()) {
                tabel.getColumnModel().getColumn(col).setCellRenderer(rightRenderer);
            }
        }
    }

    public static DefaultTableCellRenderer buatRendererUntungRugi() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(FONT_LABEL);
                String teks = String.valueOf(value);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : WARNA_TABEL_ZEBRA);
                } else {
                    c.setBackground(WARNA_TABEL_PILIH);
                }
                if (teks.startsWith("-")) {
                    c.setForeground(WARNA_ERROR);
                } else if (!teks.equals("Rp0")) {
                    c.setForeground(WARNA_SUKSES);
                } else {
                    c.setForeground(WARNA_TEKS_SEKUNDER);
                }
                return c;
            }
        };
    }

    public static DefaultTableCellRenderer buatRendererRisiko() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(FONT_LABEL);
                String teks = String.valueOf(value);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : WARNA_TABEL_ZEBRA);
                } else {
                    c.setBackground(WARNA_TABEL_PILIH);
                }
                if ("RENDAH".equals(teks)) {
                    c.setForeground(WARNA_SUKSES);
                } else if ("SEDANG".equals(teks)) {
                    c.setForeground(WARNA_PERINGATAN);
                } else if ("TINGGI".equals(teks)) {
                    c.setForeground(WARNA_ERROR);
                } else {
                    c.setForeground(WARNA_TEKS);
                }
                return c;
            }
        };
    }
}
