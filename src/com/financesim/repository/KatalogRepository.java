package com.financesim.repository;

import com.financesim.enums.JenisSkenario;
import com.financesim.enums.TingkatRisiko;
import com.financesim.exception.InputTidakValidException;
import com.financesim.exception.PenyimpananException;
import com.financesim.model.AsetInvestasi;
import com.financesim.model.Obligasi;
import com.financesim.model.ReksaDana;
import com.financesim.model.Saham;
import com.financesim.model.SkenarioSimulasi;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class KatalogRepository extends BaseRepository {
    public KatalogRepository(Database database) {
        super(database);
    }

    public AsetInvestasi buatObjekAset(int id, String kode, String nama, String jenis,
                                       TingkatRisiko risiko, BigDecimal nilaiPerUnit) throws InputTidakValidException {
        switch (jenis.toUpperCase()) {
            case "SAHAM":
                return new Saham(id, kode, nama, risiko, nilaiPerUnit);
            case "REKSADANA":
                return new ReksaDana(id, kode, nama, risiko, nilaiPerUnit);
            case "OBLIGASI":
                return new Obligasi(id, kode, nama, risiko, nilaiPerUnit);
            default:
                throw new InputTidakValidException("Jenis aset tidak dikenali: " + jenis);
        }
    }

    public List<AsetInvestasi> muatSemuaAset() throws PenyimpananException {
        List<AsetInvestasi> list = new ArrayList<>();
        String sql = "SELECT id_aset, kode_aset, nama_aset, jenis_aset, tingkat_risiko, nilai_per_unit " +
                     "FROM aset_investasi ORDER BY id_aset";
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AsetInvestasi aset = buatObjekAset(
                        rs.getInt("id_aset"),
                        rs.getString("kode_aset"),
                        rs.getString("nama_aset"),
                        rs.getString("jenis_aset"),
                        TingkatRisiko.valueOf(rs.getString("tingkat_risiko")),
                        BigDecimal.valueOf(rs.getLong("nilai_per_unit"))
                );
                list.add(aset);
            }
            return list;
        } catch (SQLException | InputTidakValidException e) {
            throw new PenyimpananException("Gagal memuat katalog aset: " + e.getMessage(), e);
        }
    }

    public void simpanAset(AsetInvestasi aset) throws PenyimpananException {
        String sql = "INSERT INTO aset_investasi (kode_aset, nama_aset, jenis_aset, tingkat_risiko, nilai_per_unit) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, aset.getKodeAset());
            ps.setString(2, aset.getNamaAset());
            ps.setString(3, aset.getJenisAset());
            ps.setString(4, aset.getTingkatRisiko().name());
            ps.setLong(5, aset.getNilaiPerUnit().longValue());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    aset.setIdAset(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menyimpan aset ke katalog: " + e.getMessage(), e);
        }
    }

    public void ubahAset(AsetInvestasi aset) throws PenyimpananException {
        String sql = "UPDATE aset_investasi SET kode_aset = ?, nama_aset = ?, jenis_aset = ?, " +
                     "tingkat_risiko = ?, nilai_per_unit = ? WHERE id_aset = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, aset.getKodeAset());
            ps.setString(2, aset.getNamaAset());
            ps.setString(3, aset.getJenisAset());
            ps.setString(4, aset.getTingkatRisiko().name());
            ps.setLong(5, aset.getNilaiPerUnit().longValue());
            ps.setInt(6, aset.getIdAset());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal mengubah aset pada katalog: " + e.getMessage(), e);
        }
    }

    public boolean asetSedangDipakai(int idAset) throws PenyimpananException {
        String sql1 = "SELECT COUNT(*) FROM kepemilikan_aset WHERE id_aset = ?";
        String sql2 = "SELECT COUNT(*) FROM detail_hasil_simulasi WHERE id_aset = ?";
        try (PreparedStatement ps1 = getConnection().prepareStatement(sql1);
             PreparedStatement ps2 = getConnection().prepareStatement(sql2)) {
            ps1.setInt(1, idAset);
            try (ResultSet rs1 = ps1.executeQuery()) {
                if (rs1.next() && rs1.getInt(1) > 0) {
                    return true;
                }
            }
            ps2.setInt(1, idAset);
            try (ResultSet rs2 = ps2.executeQuery()) {
                if (rs2.next() && rs2.getInt(1) > 0) {
                    return true;
                }
            }
            return false;
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal memeriksa keterkaitan aset: " + e.getMessage(), e);
        }
    }

    public void hapusAset(int idAset) throws PenyimpananException {
        String sql = "DELETE FROM aset_investasi WHERE id_aset = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, idAset);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menghapus aset dari katalog: " + e.getMessage(), e);
        }
    }

    public Map<JenisSkenario, SkenarioSimulasi> muatSemuaSkenario() throws PenyimpananException {
        Map<JenisSkenario, SkenarioSimulasi> map = new EnumMap<>(JenisSkenario.class);
        for (JenisSkenario j : JenisSkenario.values()) {
            map.put(j, new SkenarioSimulasi(j));
        }
        String sql = "SELECT jenis_skenario, tingkat_risiko, persentase FROM skenario_simulasi";
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                JenisSkenario jenis = JenisSkenario.valueOf(rs.getString("jenis_skenario"));
                TingkatRisiko risiko = TingkatRisiko.valueOf(rs.getString("tingkat_risiko"));
                BigDecimal persentase = BigDecimal.valueOf(rs.getDouble("persentase"));
                map.get(jenis).aturPersentase(risiko, persentase);
            }
            return map;
        } catch (SQLException | InputTidakValidException e) {
            throw new PenyimpananException("Gagal memuat skenario simulasi: " + e.getMessage(), e);
        }
    }

    public void simpanPersentaseSkenario(JenisSkenario jenis, TingkatRisiko risiko, BigDecimal persentase)
            throws PenyimpananException {
        String sql = "INSERT INTO skenario_simulasi (jenis_skenario, tingkat_risiko, persentase) " +
                     "VALUES (?, ?, ?) ON CONFLICT(jenis_skenario, tingkat_risiko) DO UPDATE SET persentase = excluded.persentase";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, jenis.name());
            ps.setString(2, risiko.name());
            ps.setDouble(3, persentase.doubleValue());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menyimpan parameter skenario: " + e.getMessage(), e);
        }
    }
}
