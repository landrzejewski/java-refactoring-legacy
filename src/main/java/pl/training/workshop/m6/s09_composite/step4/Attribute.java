package pl.training.workshop.m6.s09_composite.step4;

/**
 * Atrybut elementu. Wartość trafia do dokumentu BEZ zamiany znaków specjalnych na encje - dokładnie tak jak
 * w start. Escapowanie byłoby poprawką błędu, czyli zmianą wyniku (osobny commit, patrz README).
 */
record Attribute(String name, String value) {
    static Attribute of(String name, Object value) {
        return new Attribute(name, String.valueOf(value)); // null -> "null", jak przy sklejaniu napisów
    }

    void write(StringBuilder out) {
        out.append(' ').append(name).append("='").append(value).append('\'');
    }
}
