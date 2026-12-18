package pl.training.workshop.m9.s03_packages_to_modules.step3.loyalty;

import java.math.BigDecimal;

/**
 * Jedyne wejście modułu lojalności. Moduł sam stosuje swoją regułę naliczania i zwraca liczbę przyznanych
 * punktów (slajd 9.3: {@code int earned = loyalty.awardFor(customerId, orderTotal)}). Tabela punktów jest
 * jego własnością - moduł zamówień już jej nie zna.
 */
public class Loyalty {
    private final LoyaltyPointsRepository loyaltyPointsRepository = new LoyaltyPointsRepository();

    /** 1 punkt za każde pełne 10 zł wartości zamówienia. */
    public int awardFor(String customerId, BigDecimal orderTotal) {
        int points = orderTotal.intValue() / 10;
        loyaltyPointsRepository.save(customerId, loyaltyPointsRepository.find(customerId) + points);
        return points;
    }

    public int balanceOf(String customerId) {
        return loyaltyPointsRepository.find(customerId);
    }
}
