package com.financesim.repository;

import com.financesim.enums.KategoriProfil;
import com.financesim.enums.Peran;
import com.financesim.exception.PenyimpananException;
import com.financesim.model.AkunKeuangan;
import com.financesim.model.Pengguna;
import com.financesim.model.Portofolio;
import com.financesim.model.ProfilRisiko;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PenggunaRepository extends BaseRepository {
    private final KeuanganRepository keuanganRepository;
    private final InvestasiRepository investasiRepository;

    public PenggunaRepository(Database database,
                              KeuanganRepository keuanganRepository,
                              InvestasiRepository investasiRepository) {
        super(database);
        this.keuanganRepository = keuanganRepository;
        this.investasiRepository = investasiRepository;
    }

    public Pengguna muatPenggunaByPeran(Peran peran) throws PenyimpananException {
        String sql = "SELECT id_pengguna, nama, peran FROM pengguna WHERE peran = ? LIMIT 1";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, peran.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new PenyimpananException("Data pengguna dengan peran " + peran + " tidak ditemukan.", null);
                }
                int id = rs.getInt("id_pengguna");
                String nama = rs.getString("nama");
                AkunKeuangan akun = keuanganRepository.muatAkunKeuangan(id);
                Portofolio portofolio = investasiRepository.muatPortofolio(id);
                Pengguna pengguna = new Pengguna(id, nama, peran, akun, portofolio);
                pengguna.setProfilRisiko(muatProfilRisiko(id));
                return pengguna;
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal memuat data pengguna: " + e.getMessage(), e);
        }
    }

    public ProfilRisiko muatProfilRisiko(int idPengguna) throws PenyimpananException {
        String sql = "SELECT id_profil, skor, kategori FROM profil_risiko WHERE id_pengguna = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ProfilRisiko(
                            rs.getInt("id_profil"),
                            rs.getInt("skor"),
                            KategoriProfil.valueOf(rs.getString("kategori"))
                    );
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal memuat profil risiko: " + e.getMessage(), e);
        }
    }

    public void simpanProfilRisiko(int idPengguna, ProfilRisiko profil) throws PenyimpananException {
        String sql = "INSERT INTO profil_risiko (id_pengguna, skor, kategori) VALUES (?, ?, ?) " +
                     "ON CONFLICT(id_pengguna) DO UPDATE SET skor = excluded.skor, kategori = excluded.kategori";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            ps.setInt(2, profil.getSkor());
            ps.setString(3, profil.getKategori().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menyimpan profil risiko: " + e.getMessage(), e);
        }
    }
}
