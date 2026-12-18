package pl.training.workshop.m4.s06_extract_class.step1;

/**
 * Krok 1: nowa klasa nazwana według pojęcia - dane kontaktowe klienta zamówienia. Na razie ma jedno pole,
 * przeniesione jako pierwsze. Klasa pakietowa: klienci {@code Order} jej nie widzą.
 */
class ContactDetails {
    private final String name;

    ContactDetails(String name) {
        this.name = name;
    }

    String name() {
        return name;
    }
}
