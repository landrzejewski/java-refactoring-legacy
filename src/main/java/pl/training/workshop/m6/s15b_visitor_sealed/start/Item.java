package pl.training.workshop.m6.s15b_visitor_sealed.start;

import java.math.BigDecimal;

/** Pozycja paragonu. Otwarta hierarchia: każdy może dopisać nową klasę i nic go nie zmusi do obsłużenia jej w kasie. */
interface Item {
    BigDecimal net();
}
