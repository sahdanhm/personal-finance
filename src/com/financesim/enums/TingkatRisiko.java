package com.financesim.enums;

import java.math.BigDecimal;

public enum TingkatRisiko {
    RENDAH(1, new BigDecimal("0.02")),
    SEDANG(2, new BigDecimal("0.05")),
    TINGGI(3, new BigDecimal("0.15"));

    private final int level;
    private final BigDecimal batasPersentase;

    TingkatRisiko(int level, BigDecimal batasPersentase) {
        this.level = level;
        this.batasPersentase = batasPersentase;
    }

    public int getLevel() {
        return level;
    }

    public BigDecimal getBatasPersentase() {
        return batasPersentase;
    }
}
