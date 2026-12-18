package pl.training.workshop.m3.s04_clean_architecture.step2.web;

import java.math.BigDecimal;

/** Port wyjściowy przypadku użycia, zapisany jego językiem: „zapisz zamówienie”, nie „INSERT”. */
public interface OrderRepository {
    long save(String email, BigDecimal total);
}
