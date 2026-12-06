package com.financesim.model;

import com.financesim.enums.TingkatRisiko;
import com.financesim.exception.InputTidakValidException;

import java.math.BigDecimal;

public class ReksaDana extends AsetInvestasi {
    private static final BigDecimal FAKTOR = new BigDecimal("0.90");

    public ReksaDana(int idAset, String kodeAset, String namaAset,
                     TingkatRisiko tingkatRisiko, BigDecimal nilaiPerUnit) throws InputTidakValidException {
        super(idAset, kodeAset, namaAset, tingkatRisiko, nilaiPerUnit);
    }

    @Override
    public BigDecimal hitungNilaiBaru(BigDecimal nilaiLama, BigDecimal persentase) {
        return hitungDenganFaktor(nilaiLama, persentase, FAKTOR);
    }

    @Override
    public String getJenisAset() {
        return "REKSADANA";
    }
}
