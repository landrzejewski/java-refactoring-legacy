package pl.training.exercises.m3.ex02c_read_only_catalog.start;

import java.math.BigDecimal;
import java.util.Map;

/** Migawka katalogu partnera. „Jest katalogiem”, ale odrzuca każdą zmianę ceny - wzmocniony warunek wstępny. */
public class ReadOnlyCatalog extends Catalog {

    public ReadOnlyCatalog(String name, Map<String, BigDecimal> prices) {
        super(name, prices);
    }

    @Override
    public void changePrice(String sku, BigDecimal newPrice) {
        throw new UnsupportedOperationException("partner feed " + name() + " is read-only");
    }
}
