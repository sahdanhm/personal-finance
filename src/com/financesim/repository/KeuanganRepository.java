package com.financesim.repository;

import com.financesim.enums.JenisKategori;
import com.financesim.exception.InputTidakValidException;
import com.financesim.exception.PenyimpananException;
import com.financesim.model.AkunKeuangan;
import com.financesim.model.Kategori;
import com.financesim.model.Pemasukan;
import com.financesim.model.Pengeluaran;
import com.financesim.model.TargetTabungan;
import com.financesim.model.Transaksi;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KeuanganRepository extends BaseRepository {
    public KeuanganRepository(Database database) {
        super(database);
    }

    public List<Kategori> muatSemuaKategori() throws PenyimpananException {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT id_kategori, nama_kategori, jenis FROM kategori ORDER BY id_kategori";
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Kategori(
                        rs.getInt("id_kategori"),
                        rs.getString("nama_kategori"),
                        JenisKategori.valueOf(rs.getString("jenis"))
                ));
            }
            return list;
        } catch (SQLException | InputTidakValidException e) {
            throw new PenyimpananException("Gagal memuat daftar kategori: " + e.getMessage(), e);
        }
    }

    public AkunKeuangan muatAkunKeuangan(int idPengguna) throws PenyimpananException {
        Map<Integer, Kategori> kategoriMap = new HashMap<>();
        for (Kategori k : muatSemuaKategori()) {
            kategoriMap.put(k.getIdKategori(), k);
        }

        AkunKeuangan akun = null;
        String sqlAkun = "SELECT id_akun, saldo_kas FROM akun_keuangan WHERE id_pengguna = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sqlAkun)) {
            ps.setInt(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    akun = new AkunKeuangan(rs.getInt("id_akun"), BigDecimal.valueOf(rs.getLong("saldo_kas")));
                }
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal memuat akun keuangan: " + e.getMessage(), e);
        }

        if (akun == null) {
            return new AkunKeuangan(0, BigDecimal.ZERO);
        }

        String sqlTx = "SELECT id_transaksi, id_kategori, jenis, tanggal, nominal, keterangan " +
                       "FROM transaksi WHERE id_akun = ? ORDER BY tanggal DESC, id_transaksi DESC";
        try (PreparedStatement ps = getConnection().prepareStatement(sqlTx)) {
            ps.setInt(1, akun.getIdAkun());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Kategori kat = kategoriMap.get(rs.getInt("id_kategori"));
                    LocalDate tgl = LocalDate.parse(rs.getString("tanggal"));
                    BigDecimal nom = BigDecimal.valueOf(rs.getLong("nominal"));
                    String ket = rs.getString("keterangan");
                    String jenis = rs.getString("jenis");
                    Transaksi tx = "PEMASUKAN".equals(jenis)
                            ? new Pemasukan(tgl, nom, kat, ket)
                            : new Pengeluaran(tgl, nom, kat, ket);
                    tx.setIdTransaksi(rs.getInt("id_transaksi"));
                    akun.muatTransaksi(tx);
                }
            }
        } catch (SQLException | InputTidakValidException e) {
            throw new PenyimpananException("Gagal memuat riwayat transaksi: " + e.getMessage(), e);
        }

        String sqlTarget = "SELECT id_target, nama_target, nominal_target, tenggat, saldo_tabungan " +
                           "FROM target_tabungan WHERE id_akun = ? ORDER BY id_target";
        try (PreparedStatement ps = getConnection().prepareStatement(sqlTarget)) {
            ps.setInt(1, akun.getIdAkun());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TargetTabungan target = new TargetTabungan(
                            rs.getInt("id_target"),
                            rs.getString("nama_target"),
                            BigDecimal.valueOf(rs.getLong("nominal_target")),
                            LocalDate.parse(rs.getString("tenggat")),
                            BigDecimal.valueOf(rs.getLong("saldo_tabungan"))
                    );
                    akun.tambahTargetTabungan(target);
                }
            }
        } catch (SQLException | InputTidakValidException e) {
            throw new PenyimpananException("Gagal memuat target tabungan: " + e.getMessage(), e);
        }

        return akun;
    }

    public void simpanTransaksiDanSaldo(AkunKeuangan akun, Transaksi transaksi) throws PenyimpananException {
        jalankanDalamTransaksi(conn -> {
            String sqlTx = "INSERT INTO transaksi (id_akun, id_kategori, jenis, tanggal, nominal, keterangan) " +
                           "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlTx, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, akun.getIdAkun());
                ps.setInt(2, transaksi.getKategori().getIdKategori());
                ps.setString(3, transaksi.getJenis().name());
                ps.setString(4, transaksi.getTanggal().toString());
                ps.setLong(5, transaksi.getNominal().longValue());
                ps.setString(6, transaksi.getKeterangan());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        transaksi.setIdTransaksi(keys.getInt(1));
                    }
                }
            }

            String sqlSaldo = "UPDATE akun_keuangan SET saldo_kas = ? WHERE id_akun = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlSaldo)) {
                ps.setLong(1, akun.getSaldoKas().longValue());
                ps.setInt(2, akun.getIdAkun());
                ps.executeUpdate();
            }
        });
    }

    public void simpanTargetTabungan(AkunKeuangan akun, TargetTabungan target) throws PenyimpananException {
        String sql = "INSERT INTO target_tabungan (id_akun, nama_target, nominal_target, tenggat, saldo_tabungan) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, akun.getIdAkun());
            ps.setString(2, target.getNamaTarget());
            ps.setLong(3, target.getNominalTarget().longValue());
            ps.setString(4, target.getTenggat().toString());
            ps.setLong(5, target.getSaldoTabungan().longValue());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    target.setIdTarget(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menyimpan target tabungan: " + e.getMessage(), e);
        }
    }

    public void simpanPerubahanTabungan(AkunKeuangan akun, TargetTabungan target) throws PenyimpananException {
        jalankanDalamTransaksi(conn -> {
            try (PreparedStatement ps1 = conn.prepareStatement(
                    "UPDATE akun_keuangan SET saldo_kas = ? WHERE id_akun = ?")) {
                ps1.setLong(1, akun.getSaldoKas().longValue());
                ps1.setInt(2, akun.getIdAkun());
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE target_tabungan SET saldo_tabungan = ? WHERE id_target = ?")) {
                ps2.setLong(1, target.getSaldoTabungan().longValue());
                ps2.setInt(2, target.getIdTarget());
                ps2.executeUpdate();
            }
        });
    }
}
