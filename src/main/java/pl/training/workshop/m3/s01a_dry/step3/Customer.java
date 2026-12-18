package pl.training.workshop.m3.s01a_dry.step3;

/** Klient. Próg stałego klienta przeniesiony do {@link LoyaltyDiscount} - klient tylko niesie dane. */
record Customer(String name, int ordersCount) {
}
