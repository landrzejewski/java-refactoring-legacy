package pl.training.workshop.m7.s02_methodobject;

import java.time.LocalTime;
import java.util.List;

/**
 * Stabilny kontrakt sceny: zamówienie (także grupowe) na jeden seans.
 *
 * Wejście wyceny jest takie samo dla start i każdego kroku, więc test równoważności
 * podaje te same zamówienia wszystkim wariantom.
 *
 * @param format      2D, 3D albo IMAX
 * @param start       godzina seansu; przed 12:00 obowiązuje zniżka poranna
 * @param ticketTypes NORMAL, STUDENT, SENIOR albo CHILD - jeden wpis na bilet
 * @param vipSeats    ile z tych biletów to miejsca VIP (dopłata 10.00 za każde)
 * @param ownGlasses  klient ma własne okulary 3D, więc nie płaci 3.00 za wypożyczenie
 * @param online      zakup przez internet, opłata 2.00 za bilet
 */
public record GroupOrder(String format, LocalTime start, List<String> ticketTypes,
        int vipSeats, boolean ownGlasses, boolean online) {
}
