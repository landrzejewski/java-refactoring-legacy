package pl.training.exercises.m3.ex02a_customer_export;

import java.util.List;

/** Lista wysyłkowa dla działu marketingu: tylko klienci ze zgodą marketingową. Kontrakt - nie zmieniaj. */
public interface MarketingExport {
    List<String> mailingList(List<Customer> customers);
}
