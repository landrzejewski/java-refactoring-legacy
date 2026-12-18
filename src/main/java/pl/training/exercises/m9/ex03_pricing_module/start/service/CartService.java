package pl.training.exercises.m9.ex03_pricing_module.start.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import pl.training.exercises.m9.ex03_pricing_module.start.model.PriceRow;
import pl.training.exercises.m9.ex03_pricing_module.start.repository.PriceRepository;

/** Koszyk: wartość pozycji. Ta sama reguła promocji co w katalogu - druga kopia. */
public class CartService {
    private final PriceRepository priceRepository;

    public CartService(PriceRepository priceRepository) {
        this.priceRepository = priceRepository;
    }

    public BigDecimal linePrice(String sku, int quantity, LocalDate today) {
        PriceRow row = priceRepository.find(sku);
        if (row == null) {
            throw new IllegalStateException("no price for " + sku);
        }
        BigDecimal unitPrice = row.getPrice();
        if (row.getPromoPrice() != null && !today.isAfter(row.getPromoLastDay())) {
            unitPrice = row.getPromoPrice();
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
