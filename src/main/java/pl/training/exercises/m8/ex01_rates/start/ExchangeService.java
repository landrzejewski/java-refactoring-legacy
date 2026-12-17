package pl.training.exercises.m8.ex01_rates.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import pl.training.exercises.m8.ex01_rates.CurrencyDesk;
import pl.training.exercises.m8.ex01_rates.supplier.LegacyRateFeed;

public class ExchangeService implements CurrencyDesk {

    @Override
    public BigDecimal convert(BigDecimal amount, String from, String to) {
        if (from.equals(to)) {
            return amount.setScale(2, RoundingMode.HALF_UP);
        }
        String feed = LegacyRateFeed.download();
        BigDecimal fromRate = null;
        BigDecimal toRate = null;
        if (from.equals("PLN")) {
            fromRate = BigDecimal.ONE;
        }
        if (to.equals("PLN")) {
            toRate = BigDecimal.ONE;
        }
        for (String line : feed.split("\n")) {
            String[] p = line.split(";");
            if (p.length != 3 || p[0].equals("WALUTA")) {
                continue;
            }
            BigDecimal rate = new BigDecimal(p[2].replace(",", ".")).divide(new BigDecimal(p[1]));
            if (p[0].equals(from)) {
                fromRate = rate;
            }
            if (p[0].equals(to)) {
                toRate = rate;
            }
        }
        if (fromRate == null) {
            throw new IllegalArgumentException("Nieznana waluta: " + from);
        }
        if (toRate == null) {
            throw new IllegalArgumentException("Nieznana waluta: " + to);
        }
        return amount.multiply(fromRate).divide(toRate, 2, RoundingMode.HALF_UP);
    }

    @Override
    public String quote(String from, String to) {
        Map<String, BigDecimal> rates = new HashMap<>();
        rates.put("PLN", BigDecimal.ONE);
        List<String> lines = LegacyRateFeed.download().lines().toList();
        for (String line : lines) {
            if (!line.matches("[A-Z]{3};\\d+;.*")) {
                continue;
            }
            String[] cols = line.split(";");
            BigDecimal units = new BigDecimal(cols[1]);
            rates.put(cols[0], new BigDecimal(cols[2].replace(',', '.')).divide(units));
        }
        if (!rates.containsKey(from)) {
            throw new IllegalArgumentException("Nieznana waluta: " + from);
        }
        if (!rates.containsKey(to)) {
            throw new IllegalArgumentException("Nieznana waluta: " + to);
        }
        BigDecimal rate = rates.get(from).divide(rates.get(to), 4, RoundingMode.HALF_UP);
        return "1 " + from + " = " + rate + " " + to;
    }

    @Override
    public String board() {
        String[] lines = LegacyRateFeed.download().split("\n");
        String date = lines[0].substring(lines[0].indexOf(';') + 1).trim();
        TreeMap<String, String> sorted = new TreeMap<>();
        for (int i = 2; i < lines.length; i++) {
            String[] p = lines[i].trim().split(";");
            if (p.length < 3) {
                continue;
            }
            BigDecimal perUnit = new BigDecimal(p[2].replace(",", ".")).divide(new BigDecimal(p[1]));
            sorted.put(p[0], perUnit.setScale(4, RoundingMode.HALF_UP).toPlainString());
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Kursy srednie z dnia ").append(date).append(" (PLN za 1 jednostke)\n");
        for (Map.Entry<String, String> e : sorted.entrySet()) {
            sb.append(e.getKey()).append(" ").append(e.getValue()).append("\n");
        }
        return sb.toString();
    }
}
