package com.financesim.model;

import com.financesim.enums.JenisSkenario;
import com.financesim.enums.TingkatRisiko;
import com.financesim.exception.InputTidakValidException;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class SkenarioSimulasi {
    private final JenisSkenario jenisSkenario;
    private final Map<TingkatRisiko, BigDecimal> persentasePerRisiko;

    public SkenarioSimulasi(JenisSkenario jenisSkenario) {
        this.jenisSkenario = jenisSkenario;
        this.persentasePerRisiko = new EnumMap<>(TingkatRisiko.class);
        for (TingkatRisiko r : TingkatRisiko.values()) {
            this.persentasePerRisiko.put(r, BigDecimal.ZERO);
        }
    }

    public void aturPersentase(TingkatRisiko risiko, BigDecimal persentase) throws InputTidakValidException {
        if (risiko == null || persentase == null) {
            throw new InputTidakValidException("Tingkat risiko dan persentase wajib diisi.");
        }
        if (persentase.abs().compareTo(risiko.getBatasPersentase()) > 0) {
            int batasPersen = risiko.getBatasPersentase().multiply(BigDecimal.valueOf(100)).intValue();
            throw new InputTidakValidException(
                    "Persentase untuk risiko " + risiko.name() + " tidak boleh melebihi +/-" + batasPersen + "%.");
        }
        this.persentasePerRisiko.put(risiko, persentase);
    }

    public BigDecimal getPersentase(TingkatRisiko risiko) {
        return persentasePerRisiko.getOrDefault(risiko, BigDecimal.ZERO);
    }

    public JenisSkenario getJenisSkenario() {
        return jenisSkenario;
    }

    public Map<TingkatRisiko, BigDecimal> getPersentasePerRisiko() {
        return Collections.unmodifiableMap(persentasePerRisiko);
    }

    @Override
    public String toString() {
        return jenisSkenario.name();
    }
}
