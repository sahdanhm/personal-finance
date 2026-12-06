package com.financesim.repository;

import com.financesim.exception.PenyimpananException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static Database instance;
    private static String dbPath = "finance_sim.db";
    private Connection connection;

    private Database() {
    }

    public static synchronized void setDbPath(String path) {
        if (instance != null) {
            instance.tutupKoneksi();
            instance = null;
        }
        dbPath = path;
    }

    public static synchronized Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public synchronized Connection getConnection() throws PenyimpananException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
                try (Statement st = connection.createStatement()) {
                    st.execute("PRAGMA foreign_keys = ON;");
                }
            }
            return connection;
        } catch (ClassNotFoundException | SQLException e) {
            throw new PenyimpananException("Gagal membuka koneksi basis data SQLite: " + e.getMessage(), e);
        }
    }

    public synchronized void tutupKoneksi() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ignored) {
            }
            connection = null;
        }
    }

    public void buatSkema() throws PenyimpananException {
        Connection conn = getConnection();
        String[] ddl = {
            "CREATE TABLE IF NOT EXISTS pengguna (" +
            "  id_pengguna INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  nama TEXT NOT NULL," +
            "  peran TEXT NOT NULL" +
            ");",

            "CREATE TABLE IF NOT EXISTS profil_risiko (" +
            "  id_profil INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  id_pengguna INTEGER NOT NULL UNIQUE," +
            "  skor INTEGER NOT NULL," +
            "  kategori TEXT NOT NULL," +
            "  FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)" +
            ");",

            "CREATE TABLE IF NOT EXISTS akun_keuangan (" +
            "  id_akun INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  id_pengguna INTEGER NOT NULL UNIQUE," +
            "  saldo_kas INTEGER NOT NULL DEFAULT 0," +
            "  FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)" +
            ");",

            "CREATE TABLE IF NOT EXISTS kategori (" +
            "  id_kategori INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  nama_kategori TEXT NOT NULL," +
            "  jenis TEXT NOT NULL" +
            ");",

            "CREATE TABLE IF NOT EXISTS transaksi (" +
            "  id_transaksi INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  id_akun INTEGER NOT NULL," +
            "  id_kategori INTEGER NOT NULL," +
            "  jenis TEXT NOT NULL," +
            "  tanggal TEXT NOT NULL," +
            "  nominal INTEGER NOT NULL," +
            "  keterangan TEXT," +
            "  FOREIGN KEY (id_akun) REFERENCES akun_keuangan(id_akun)," +
            "  FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)" +
            ");",

            "CREATE TABLE IF NOT EXISTS target_tabungan (" +
            "  id_target INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  id_akun INTEGER NOT NULL," +
            "  nama_target TEXT NOT NULL," +
            "  nominal_target INTEGER NOT NULL," +
            "  tenggat TEXT NOT NULL," +
            "  saldo_tabungan INTEGER NOT NULL DEFAULT 0," +
            "  FOREIGN KEY (id_akun) REFERENCES akun_keuangan(id_akun)" +
            ");",

            "CREATE TABLE IF NOT EXISTS aset_investasi (" +
            "  id_aset INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  kode_aset TEXT NOT NULL UNIQUE," +
            "  nama_aset TEXT NOT NULL," +
            "  jenis_aset TEXT NOT NULL," +
            "  tingkat_risiko TEXT NOT NULL," +
            "  nilai_per_unit INTEGER NOT NULL" +
            ");",

            "CREATE TABLE IF NOT EXISTS skenario_simulasi (" +
            "  jenis_skenario TEXT NOT NULL," +
            "  tingkat_risiko TEXT NOT NULL," +
            "  persentase REAL NOT NULL," +
            "  PRIMARY KEY (jenis_skenario, tingkat_risiko)" +
            ");",

            "CREATE TABLE IF NOT EXISTS kepemilikan_aset (" +
            "  id_kepemilikan INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  id_pengguna INTEGER NOT NULL," +
            "  id_aset INTEGER NOT NULL," +
            "  jumlah_unit INTEGER NOT NULL," +
            "  modal_pembelian INTEGER NOT NULL," +
            "  nilai_saat_ini INTEGER NOT NULL," +
            "  FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)," +
            "  FOREIGN KEY (id_aset) REFERENCES aset_investasi(id_aset)" +
            ");",

            "CREATE TABLE IF NOT EXISTS hasil_simulasi (" +
            "  id_hasil INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  id_pengguna INTEGER NOT NULL," +
            "  tanggal_simulasi TEXT NOT NULL," +
            "  jenis_skenario TEXT NOT NULL," +
            "  jumlah_periode INTEGER NOT NULL," +
            "  nilai_awal INTEGER NOT NULL," +
            "  nilai_akhir INTEGER NOT NULL," +
            "  FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)" +
            ");",

            "CREATE TABLE IF NOT EXISTS detail_hasil_simulasi (" +
            "  id_detail INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  id_hasil INTEGER NOT NULL," +
            "  id_aset INTEGER NOT NULL," +
            "  nilai_akhir INTEGER NOT NULL," +
            "  FOREIGN KEY (id_hasil) REFERENCES hasil_simulasi(id_hasil)," +
            "  FOREIGN KEY (id_aset) REFERENCES aset_investasi(id_aset)" +
            ");"
        };

        try (Statement st = conn.createStatement()) {
            for (String sql : ddl) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal membuat skema basis data: " + e.getMessage(), e);
        }

        isiDataAwal();
    }

    private void isiDataAwal() throws PenyimpananException {
        Connection conn = getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM pengguna")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal memeriksa data awal: " + e.getMessage(), e);
        }

        try {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO pengguna (id_pengguna, nama, peran) VALUES (?, ?, ?)")) {
                ps.setInt(1, 1);
                ps.setString(2, "Pengguna Utama");
                ps.setString(3, "PENGGUNA");
                ps.executeUpdate();

                ps.setInt(1, 2);
                ps.setString(2, "Administrator");
                ps.setString(3, "ADMINISTRATOR");
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO akun_keuangan (id_akun, id_pengguna, saldo_kas) VALUES (1, 1, 0)")) {
                ps.executeUpdate();
            }

            String[][] kategoriAwal = {
                {"Gaji", "PEMASUKAN"},
                {"Bonus", "PEMASUKAN"},
                {"Makan", "PENGELUARAN"},
                {"Transportasi", "PENGELUARAN"},
                {"Tagihan", "PENGELUARAN"},
                {"Hiburan", "PENGELUARAN"}
            };
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO kategori (nama_kategori, jenis) VALUES (?, ?)")) {
                for (String[] k : kategoriAwal) {
                    ps.setString(1, k[0]);
                    ps.setString(2, k[1]);
                    ps.executeUpdate();
                }
            }

            Object[][] asetAwal = {
                {"STNU", "Saham Teknologi Nusa", "SAHAM", "TINGGI", 100000L},
                {"RDCS", "Reksa Dana Campuran Sejahtera", "REKSADANA", "SEDANG", 50000L},
                {"ONC", "Obligasi Negara Contoh", "OBLIGASI", "RENDAH", 1000000L}
            };
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO aset_investasi (kode_aset, nama_aset, jenis_aset, tingkat_risiko, nilai_per_unit) " +
                    "VALUES (?, ?, ?, ?, ?)")) {
                for (Object[] a : asetAwal) {
                    ps.setString(1, (String) a[0]);
                    ps.setString(2, (String) a[1]);
                    ps.setString(3, (String) a[2]);
                    ps.setString(4, (String) a[3]);
                    ps.setLong(5, (Long) a[4]);
                    ps.executeUpdate();
                }
            }

            Object[][] skenarioAwal = {
                {"NAIK", "RENDAH", 0.01},
                {"NAIK", "SEDANG", 0.03},
                {"NAIK", "TINGGI", 0.10},
                {"STABIL", "RENDAH", 0.00},
                {"STABIL", "SEDANG", 0.00},
                {"STABIL", "TINGGI", 0.00},
                {"TURUN", "RENDAH", -0.01},
                {"TURUN", "SEDANG", -0.03},
                {"TURUN", "TINGGI", -0.10}
            };
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO skenario_simulasi (jenis_skenario, tingkat_risiko, persentase) VALUES (?, ?, ?)")) {
                for (Object[] s : skenarioAwal) {
                    ps.setString(1, (String) s[0]);
                    ps.setString(2, (String) s[1]);
                    ps.setDouble(3, (Double) s[2]);
                    ps.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            throw new PenyimpananException("Gagal mengisi data awal basis data: " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }
}
