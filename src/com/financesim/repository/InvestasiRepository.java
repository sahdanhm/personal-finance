package com.financesim.repository;

import com.financesim.exception.PenyimpananException;
import com.financesim.model.AkunKeuangan;
import com.financesim.model.AsetInvestasi;
import com.financesim.model.HasilSimulasi;
import com.financesim.model.KepemilikanAset;
import com.financesim.model.Portofolio;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class InvestasiRepository extends BaseRepository {
    private final KatalogRepository katalogRepository;

    public InvestasiRepository(Database database, KatalogRepository katalogRepository) {
        super(database);
        this.katalogRepository = katalogRepository;
    }

    public Portofolio muatPortofolio(int idPengguna) throws PenyimpananException {
        Portofolio portofolio = new Portofolio(idPengguna);
        Map<Integer, AsetInvestasi> asetMap = new HashMap<>();
        for (AsetInvestasi a : katalogRepository.muatSemuaAset()) {
            asetMap.put(a.getIdAset(), a);
        }

        String sql = "SELECT id_kepemilikan, id_aset, jumlah_unit, modal_pembelian, nilai_saat_ini " +
                     "FROM kepemilikan_aset WHERE id_pengguna = ? ORDER BY id_kepemilikan";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AsetInvestasi aset = asetMap.get(rs.getInt("id_aset"));
                    if (aset != null) {
                        KepemilikanAset k = new KepemilikanAset(
                                rs.getInt("id_kepemilikan"),
                                aset,
                                rs.getInt("jumlah_unit"),
                                BigDecimal.valueOf(rs.getLong("modal_pembelian")),
                                BigDecimal.valueOf(rs.getLong("nilai_saat_ini"))
                        );
                        portofolio.muatKepemilikan(k);
                    }
                }
            }
            return portofolio;
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal memuat portofolio investasi: " + e.getMessage(), e);
        }
    }

    public void simpanPembelian(int idPengguna, AkunKeuangan akun, KepemilikanAset kepemilikan)
            throws PenyimpananException {
        jalankanDalamTransaksi(conn -> {
            try (PreparedStatement psSaldo = conn.prepareStatement(
                    "UPDATE akun_keuangan SET saldo_kas = ? WHERE id_akun = ?")) {
                psSaldo.setLong(1, akun.getSaldoKas().longValue());
                psSaldo.setInt(2, akun.getIdAkun());
                psSaldo.executeUpdate();
            }

            if (kepemilikan.getIdKepemilikan() == 0) {
                String sqlIns = "INSERT INTO kepemilikan_aset (id_pengguna, id_aset, jumlah_unit, modal_pembelian, nilai_saat_ini) " +
                                "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlIns, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idPengguna);
                    ps.setInt(2, kepemilikan.getAset().getIdAset());
                    ps.setInt(3, kepemilikan.getJumlahUnit());
                    ps.setLong(4, kepemilikan.getModalPembelian().longValue());
                    ps.setLong(5, kepemilikan.getNilaiSaatIni().longValue());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            kepemilikan.setIdKepemilikan(keys.getInt(1));
                        }
                    }
                }
            } else {
                String sqlUpd = "UPDATE kepemilikan_aset SET jumlah_unit = ?, modal_pembelian = ?, nilai_saat_ini = ? " +
                                "WHERE id_kepemilikan = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlUpd)) {
                    ps.setInt(1, kepemilikan.getJumlahUnit());
                    ps.setLong(2, kepemilikan.getModalPembelian().longValue());
                    ps.setLong(3, kepemilikan.getNilaiSaatIni().longValue());
                    ps.setInt(4, kepemilikan.getIdKepemilikan());
                    ps.executeUpdate();
                }
            }
        });
    }

    public void simpanPenjualan(AkunKeuangan akun, KepemilikanAset kepemilikan) throws PenyimpananException {
        jalankanDalamTransaksi(conn -> {
            try (PreparedStatement psSaldo = conn.prepareStatement(
                    "UPDATE akun_keuangan SET saldo_kas = ? WHERE id_akun = ?")) {
                psSaldo.setLong(1, akun.getSaldoKas().longValue());
                psSaldo.setInt(2, akun.getIdAkun());
                psSaldo.executeUpdate();
            }
            try (PreparedStatement psDel = conn.prepareStatement(
                    "DELETE FROM kepemilikan_aset WHERE id_kepemilikan = ?")) {
                psDel.setInt(1, kepemilikan.getIdKepemilikan());
                psDel.executeUpdate();
            }
        });
    }

    public void simpanHasil(int idPengguna, HasilSimulasi hasil) throws PenyimpananException {
        jalankanDalamTransaksi(conn -> {
            String sqlHasil = "INSERT INTO hasil_simulasi (id_pengguna, tanggal_simulasi, jenis_skenario, " +
                              "jumlah_periode, nilai_awal, nilai_akhir) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlHasil, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idPengguna);
                ps.setString(2, hasil.getTanggalSimulasi().toString());
                ps.setString(3, hasil.getSkenario().getJenisSkenario().name());
                ps.setInt(4, hasil.getJumlahPeriode());
                ps.setLong(5, hasil.getNilaiAwal().longValue());
                ps.setLong(6, hasil.getNilaiAkhir().longValue());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        hasil.setIdHasil(keys.getInt(1));
                    }
                }
            }

            String sqlDetail = "INSERT INTO detail_hasil_simulasi (id_hasil, id_aset, nilai_akhir) VALUES (?, ?, ?)";
            String sqlUpdNilai = "UPDATE kepemilikan_aset SET nilai_saat_ini = ? WHERE id_kepemilikan = ?";

            try (PreparedStatement psDet = conn.prepareStatement(sqlDetail);
                 PreparedStatement psUpd = conn.prepareStatement(sqlUpdNilai)) {
                for (Map.Entry<KepemilikanAset, BigDecimal> entry : hasil.getNilaiAkhirPerAset().entrySet()) {
                    KepemilikanAset k = entry.getKey();
                    long nilaiBaru = entry.getValue().longValue();

                    psDet.setInt(1, hasil.getIdHasil());
                    psDet.setInt(2, k.getAset().getIdAset());
                    psDet.setLong(3, nilaiBaru);
                    psDet.executeUpdate();

                    psUpd.setLong(1, nilaiBaru);
                    psUpd.setInt(2, k.getIdKepemilikan());
                    psUpd.executeUpdate();
                }
            }
        });
    }
}
