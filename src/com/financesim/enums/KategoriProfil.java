package com.financesim.enums;

public enum KategoriProfil {
    KONSERVATIF(TingkatRisiko.RENDAH),
    MODERAT(TingkatRisiko.SEDANG),
    AGRESIF(TingkatRisiko.TINGGI);

    private final TingkatRisiko tingkatMaksimal;

    KategoriProfil(TingkatRisiko tingkatMaksimal) {
        this.tingkatMaksimal = tingkatMaksimal;
    }

    public TingkatRisiko getTingkatMaksimal() {
        return tingkatMaksimal;
    }
}
