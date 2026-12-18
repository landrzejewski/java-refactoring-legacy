package pl.training.exercises.m3.ex01a_free_shipping.start;

import java.math.BigDecimal;
import java.util.List;

/** E-mail z potwierdzeniem. Ta sama reguła, postać druga: strumień i znak różnicy. */
class ConfirmationMail {

    String shippingNote(List<BigDecimal> linePrices) {
        BigDecimal missing = new BigDecimal("200").subtract(linePrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
        return missing.signum() > 0
                ? "Do darmowej dostawy brakuje " + missing.setScale(2) + " zł. Dostawa: 14.99 zł."
                : "Dostawa gratis.";
    }
}
