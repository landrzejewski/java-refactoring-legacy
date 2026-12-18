package pl.training.exercises.m8.ex01c_payment_plan.solution;

import pl.training.exercises.m8.ex01c_payment_plan.Order;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentPlan;

/** Funkcyjny rdzeń: decyzja o płatności bez dostępu do bramki, kolejki ani poczty. */
interface PaymentPlanner {
    PaymentPlan plan(Order order);
}
