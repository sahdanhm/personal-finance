package com.financesim.service;

import com.financesim.enums.JenisSkenario;
import com.financesim.enums.Peran;
import com.financesim.enums.TingkatRisiko;
import com.financesim.exception.AksesDitolakException;
import com.financesim.exception.InputTidakValidException;
import com.financesim.exception.PenyimpananException;
import com.financesim.model.AsetInvestasi;
import com.financesim.model.Pengguna;
import com.financesim.model.SkenarioSimulasi;
import com.financesim.repository.KatalogRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class KatalogService {
    private final KatalogRepository repository;

    public KatalogService(KatalogRepository repository) {
        this.repository = repository;
    }

    public void pastikanAdministrator(Pengguna pelaku) throws AksesDitolakException {
        if (pelaku == null || pelaku.getPeran() != Peran.ADMINISTRATOR) {
            throw new AksesDitolakException(
                    "Akses ditolak: hanya Administrator yang diperbolehkan mengubah katalog aset dan parameter skenario.");
        }
    }

    public List<AsetInvestasi> daftarAset() throws PenyimpananException {
        return repository.muatSemuaAset();
    }

    public AsetInvestasi tambahAset(Pengguna pelaku, String kode, String nama, String jenis,
                                    TingkatRisiko risiko, BigDecimal nilaiPerUnit)
            throws AksesDitolakException, InputTidakValidException, PenyimpananException {
        pastikanAdministrator(pelaku);
        AsetInvestasi aset = repository.buatObjekAset(0, kode, nama, jenis, risiko, nilaiPerUnit);
        repository.simpanAset(aset);
        return aset;
    }

    public AsetInvestasi ubahAset(Pengguna pelaku, int idAset, String kode, String nama, String jenis,
                                  TingkatRisiko risiko, BigDecimal nilaiPerUnit)
            throws AksesDitolakException, InputTidakValidException, PenyimpananException {
        pastikanAdministrator(pelaku);
        AsetInvestasi aset = repository.buatObjekAset(idAset, kode, nama, jenis, risiko, nilaiPerUnit);
        repository.ubahAset(aset);
        return aset;
    }

    public void hapusAset(Pengguna pelaku, int idAset)
            throws AksesDitolakException, InputTidakValidException, PenyimpananException {
        pastikanAdministrator(pelaku);
        if (repository.asetSedangDipakai(idAset)) {
            throw new InputTidakValidException(
                    "Aset tidak dapat dihapus karena masih dimiliki Pengguna atau tercatat pada riwayat simulasi.");
        }
        repository.hapusAset(idAset);
    }

    public Map<JenisSkenario, SkenarioSimulasi> daftarSkenario() throws PenyimpananException {
        return repository.muatSemuaSkenario();
    }

    public void ubahPersentaseSkenario(Pengguna pelaku, JenisSkenario jenis,
                                       TingkatRisiko risiko, BigDecimal persentase)
            throws AksesDitolakException, InputTidakValidException, PenyimpananException {
        pastikanAdministrator(pelaku);
        SkenarioSimulasi validator = new SkenarioSimulasi(jenis);
        validator.aturPersentase(risiko, persentase);
        repository.simpanPersentaseSkenario(jenis, risiko, persentase);
    }
}
