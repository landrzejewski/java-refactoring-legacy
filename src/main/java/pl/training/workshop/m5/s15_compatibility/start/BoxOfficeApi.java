package pl.training.workshop.m5.s15_compatibility.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s15: publiczne API biblioteki kasowej.
 *
 * Korzystają z niego skompilowane wtyczki partnerów. Ich pliki {@code .class} odwołują się do metody
 * po pełnym opisie (deskryptorze) {@code quote(StudentTicket)}, a nie po nazwie.
 */
public final class BoxOfficeApi {
    public Money quote(StudentTicket ticket) {
        return ticket.price();
    }
}
