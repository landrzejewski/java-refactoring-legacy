package pl.training.workshop.m5.s12_bridgemethods.step1;

import pl.training.workshop.shared.Money;
import pl.training.workshop.m5.s12_bridgemethods.Ticket;

/**
 * Krok 1 sceny s12: Extract Interface z parametrem typu.
 *
 * Generyczna rola reguły cenowej. Po erasure {@code apply(T)} to {@code apply(Ticket)}, więc każda
 * implementacja z konkretnym {@code T} (np. {@code StudentTicket}) dostaje od kompilatora syntetyczną
 * metodę bridge {@code apply(Ticket)}, która rzutuje argument i woła właściwe {@code apply}.
 * Źródło jej nie pokazuje, ale widzą ją refleksja, {@code javap -p} i stack trace.
 */
public interface PriceRule<T extends Ticket> {
    Money apply(T ticket);
}
