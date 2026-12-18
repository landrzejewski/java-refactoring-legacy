package pl.training.workshop.m5.s05_extract_interface.step1;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pl.training.workshop.m5.s05_extract_interface.VatRate;

/**
 * Produkt katalogu: cena, stany magazynowe, zdjęcia, opis SEO, wymiary. W prawdziwym sklepie ta klasa ma kilkadziesiąt
 * metod i zależy od pół systemu. Faktura korzysta z trzech z nich.
 */
public class Product implements Billable {
    private final String sku;
    private final String name;
    private final BigDecimal netPrice;
    private final VatRate vatRate;
    private final List<String> photoUrls = new ArrayList<>();
    private int stockLevel;
    private int reserved;
    private String seoDescription = "";
    private int weightGrams;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Product(String sku, String name, BigDecimal netPrice, VatRate vatRate) {
        this.sku = sku;
        this.name = name;
        this.netPrice = netPrice;
        this.vatRate = vatRate;
    }

    public String sku() {
        return sku;
    }

    @Override
    public String name() {
        return name;
    }

    public BigDecimal netPrice() {
        return netPrice;
    }

    @Override
    public VatRate vatRate() {
        return vatRate;
    }

    @Override
    public BigDecimal netAmount() {
        return netPrice;
    }

    // --- magazyn ---

    public void receiveStock(int quantity) {
        stockLevel += quantity;
    }

    public boolean reserve(int quantity) {
        if (available() < quantity) {
            return false;
        }
        reserved += quantity;
        return true;
    }

    public int available() {
        return stockLevel - reserved;
    }

    // --- zdjęcia ---

    public void addPhoto(String url) {
        photoUrls.add(url);
    }

    public List<String> photos() {
        return List.copyOf(photoUrls);
    }

    public String thumbnail() {
        return photoUrls.isEmpty() ? "/img/placeholder.png" : photoUrls.getFirst();
    }

    // --- SEO ---

    public String seoSlug() {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
    }

    public String seoTitle() {
        return name + " | ShopLegacy";
    }

    public void describeForSeo(String description) {
        this.seoDescription = description;
    }

    public String seoDescription() {
        return seoDescription;
    }

    // --- logistyka ---

    public void setWeightGrams(int weightGrams) {
        this.weightGrams = weightGrams;
    }

    public int weightGrams() {
        return weightGrams;
    }
}
