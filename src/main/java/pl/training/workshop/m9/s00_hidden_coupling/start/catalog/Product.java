package pl.training.workshop.m9.s00_hidden_coupling.start.catalog;

import java.math.BigDecimal;

/**
 * Produkt „dla wszystkich”: w jednej klasie pola katalogu, magazynu i księgowości.
 * To sprzężenie przez model (slajd 9, „Postacie sprzężenia”): zmiana pola potrzebnego księgowości
 * dotyka zamówień i raportów, które tego pola nawet nie używają.
 */
public class Product {
    // katalog
    private String sku;
    private String name;
    private BigDecimal price;
    // magazyn
    private int stock;
    private String warehouseLocation;
    // księgowość
    private BigDecimal taxRate;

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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getWarehouseLocation() {
        return warehouseLocation;
    }

    public void setWarehouseLocation(String warehouseLocation) {
        this.warehouseLocation = warehouseLocation;
    }

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }
}
