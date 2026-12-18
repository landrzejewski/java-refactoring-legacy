package pl.training.workshop.m6.s04_encapsulatefactory.step2.tickets;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: Move Method - decyzja "który bilet dla którego rzędu" przeniesiona z klienta do fabryki.
 *
 * <p>Metody {@code standard} i {@code vip} zastąpiła jedna {@code forSeat}, a liczba 10 dostała nazwę
 * {@code VIP_FROM_ROW}. Warunek {@code if} nadal istnieje, ale w jednym miejscu, które zajmuje się tylko tworzeniem.
 * Klasy biletów są jeszcze publiczne - to zostaje na krok 3.
 */
public final class Tickets {
    private static final int VIP_FROM_ROW = 10;

    private Tickets() {
    }

    public static Ticket forSeat(String title, Money base, int row) {
        if (row >= VIP_FROM_ROW) {
            return new VipTicket(title, base, row);
        }
        return new StandardTicket(title, base, row);
    }
}
