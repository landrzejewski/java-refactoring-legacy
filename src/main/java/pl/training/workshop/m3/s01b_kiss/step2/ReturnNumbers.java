package pl.training.workshop.m3.s01b_kiss.step2;

/** Walidacja numeru zwrotu w jednej linii. Krótko nie znaczy prosto (slajd 3.1 „Prostota a zwięzłość”). */
final class ReturnNumbers {

    private ReturnNumbers() {
    }

    static boolean valid(String n) {
        return n != null && n.matches("ZW-20\\d{2}-(?!0{6})\\d{6}");
    }
}
