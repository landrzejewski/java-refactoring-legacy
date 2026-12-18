package pl.training.exercises.m9.ex03_pricing_module.start.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import pl.training.exercises.m9.ex03_pricing_module.start.model.PriceRow;
import pl.training.exercises.m9.ex03_pricing_module.start.repository.PriceRepository;

/** Panel cenowy: zmiana ceny i uruchomienie promocji. */
public class PriceAdminService {
    private final PriceRepository priceRepository;

    public PriceAdminService(PriceRepository priceRepository) {
        this.priceRepository = priceRepository;
    }

    public void changePrice(String sku, BigDecimal price) {
        PriceRow row = priceRepository.find(sku);
        if (row == null) {
            priceRepository.save(new PriceRow(sku, price));
        } else {
            row.setPrice(price);
            priceRepository.save(row);
        }
    }

    public void startPromotion(String sku, BigDecimal promoPrice, LocalDate lastDay) {
        PriceRow row = priceRepository.find(sku);
        if (row == null) {
            throw new IllegalStateException("no price for " + sku);
        }
        row.setPromoPrice(promoPrice);
        row.setPromoLastDay(lastDay);
        priceRepository.save(row);
    }
}
