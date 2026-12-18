package pl.training.workshop.m8.s01c_parallel_run.step2;

import pl.training.workshop.m8.s01c_parallel_run.Cart;
import pl.training.workshop.m8.s01c_parallel_run.QuotePlan;

/** Funkcyjny rdzeń: decyzja bez skutków ubocznych. Wywołanie planera niczego nie zmienia. */
interface QuotePlanner {
    QuotePlan plan(Cart cart);
}
