package pl.training.workshop.m6.s07_decorator.step3;

import pl.training.workshop.m6.s07_decorator.TicketOrder;

/**
 * Krok 3: jedyne miejsce składania łańcucha dekoratorów.
 *
 * <p>Kolejność owijania jest kontraktem: odtwarza kolejność dodatków w opisie ze start
 * (rdzeń, VIP, okulary, ubezpieczenie). Cena od kolejności nie zależy, bo dodatki są kwotowe,
 * ale opis tak. Gdyby któryś dodatek był procentowy, kolejność zmieniałaby też cenę.
 *
 * <p>Koszt wzorca: udekorowany bilet to inny obiekt niż rdzeń, więc {@code instanceof},
 * {@code getClass()} i {@code equals} widzą tylko zewnętrzną warstwę. Pokazuje to
 * {@code S07SolutionTest}.
 *
 * <p>Kiedy to przesada: przy jednym, dwóch stałych dodatkach flaga i {@code if} są prostsze
 * i łatwiej je śledzić w debugerze. Dekoratory opłacają się, gdy dodatków przybywa, są
 * niezależne i łączą się w dowolne kombinacje. Dodatek, który musi zmienić środek algorytmu
 * (a nie tylko dołożyć coś przed lub po), nie nadaje się na dekorator.
 */
public final class TicketAssembler {
    public PricedTicket assemble(TicketOrder order) {
        PricedTicket ticket = new Ticket(order.title(), order.format(), order.base());
        if (order.vip()) {
            ticket = new VipSeat(ticket);
        }
        // Reguła "okulary tylko dla 3D bez własnych" przeszła tu z konstruktora rdzenia.
        if (order.format().equals("3D") && !order.ownGlasses()) {
            ticket = new Glasses3D(ticket);
        }
        if (order.insurance()) {
            ticket = new Insurance(ticket);
        }
        return ticket;
    }
}
