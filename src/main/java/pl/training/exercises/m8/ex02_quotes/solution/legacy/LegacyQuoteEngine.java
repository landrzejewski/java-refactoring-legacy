package pl.training.exercises.m8.ex02_quotes.solution.legacy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Silnik wycen ze starego systemu spedycyjnego - bez zmian względem kodu startowego. Figowiec go nie poprawia,
 * tylko odcina od niego kolejne typy przesyłek. Zniknie, gdy ostatni typ przejdzie na nową ścieżkę.
 */
public class LegacyQuoteEngine {

    public String calc(String t, int g, int l, int w, int h, String dv) {
        BigDecimal p;
        BigDecimal ins = BigDecimal.ZERO;
        if (t.equals("L")) {
            if (g <= 500) {
                p = new BigDecimal("5.50");
            } else if (g <= 1000) {
                p = new BigDecimal("8.00");
            } else {
                return "ERR:List moze wazyc najwyzej 1000 g";
            }
        } else if (t.equals("P")) {
            if (g > 30000) {
                return "ERR:Paczka moze wazyc najwyzej 30 kg";
            }
            p = new BigDecimal("14.00");
            if (g > 5000) {
                int kg = (g - 5000 + 999) / 1000;
                p = p.add(new BigDecimal("1.20").multiply(new BigDecimal(kg)));
            }
            int max = l;
            if (w > max) {
                max = w;
            }
            if (h > max) {
                max = h;
            }
            if (max > 100 || l + w + h > 200) {
                p = p.add(new BigDecimal("25.00"));
            }
            if (dv != null && !dv.isEmpty()) {
                BigDecimal v = new BigDecimal(dv);
                if (v.compareTo(new BigDecimal("500")) > 0) {
                    ins = v.multiply(new BigDecimal("0.01")).setScale(2, RoundingMode.HALF_UP);
                }
            }
        } else if (t.equals("PL")) {
            if (g > 1000000) {
                return "ERR:Paleta moze wazyc najwyzej 1000 kg";
            }
            p = new BigDecimal("120.00");
            if (g > 300000) {
                int kg = (g - 300000 + 999) / 1000;
                p = p.add(new BigDecimal("0.35").multiply(new BigDecimal(kg)));
            }
            if (dv != null && !dv.isEmpty()) {
                BigDecimal v = new BigDecimal(dv);
                if (v.compareTo(new BigDecimal("500")) > 0) {
                    ins = v.multiply(new BigDecimal("0.005")).setScale(2, RoundingMode.HALF_UP);
                }
            }
        } else {
            return "ERR:Nieznany typ przesylki: " + t;
        }
        return p.add(ins).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
