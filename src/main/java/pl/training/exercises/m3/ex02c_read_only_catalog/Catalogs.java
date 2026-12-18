package pl.training.exercises.m3.ex02c_read_only_catalog;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Kontrakt ćwiczenia: katalogi sklepu. Własny katalog można przeceniać, katalog partnera to migawka z jego
 * pliku - ceny ustala partner. Nie zmieniaj.
 */
public interface Catalogs {
    void addOwnCatalog(String name, Map<String, BigDecimal> prices);

    void addPartnerFeed(String name, Map<String, BigDecimal> prices);

    BigDecimal price(String catalog, String sku);

    /** Promocja: obniża o podany procent ceny we wszystkich katalogach, które sklep może zmieniać. */
    void discountAll(int percent);
}
