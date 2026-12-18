package pl.training.workshop.m9.s05_bounded_context.start.shared;

/**
 * Start: jeden {@code Product} dla całego sklepu. Pola należą do trzech działów naraz:
 * katalog (nazwa, kategoria, cena katalogowa), magazyn (waga, lokalizacja), księgowość (konto przychodu).
 *
 * <p>Każda zmiana tej klasy wymaga uzgodnień ze wszystkimi trzema działami, a każdy dział widzi pola,
 * które go nie dotyczą. Słowo „produkt” znaczy w każdym dziale coś innego (slajd 9.5).
 */
public class Product {
    // katalog
    private String sku;
    private String name;
    private String category;
    private Money listPrice;
    // magazyn
    private int weightGrams;
    private String location;
    // księgowość
    private String revenueAccount;

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Money getListPrice() {
        return listPrice;
    }

    public void setListPrice(Money listPrice) {
        this.listPrice = listPrice;
    }

    public int getWeightGrams() {
        return weightGrams;
    }

    public void setWeightGrams(int weightGrams) {
        this.weightGrams = weightGrams;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getRevenueAccount() {
        return revenueAccount;
    }

    public void setRevenueAccount(String revenueAccount) {
        this.revenueAccount = revenueAccount;
    }
}
