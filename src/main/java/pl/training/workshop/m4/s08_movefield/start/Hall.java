package pl.training.workshop.m4.s08_movefield.start;

/**
 * Sala kinowa. Na razie zna tylko swoją nazwę. Układ sali, w tym to, od którego rzędu są miejsca VIP,
 * jest zapisany gdzie indziej.
 */
public final class Hall {
    private final String name;

    public Hall(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }
}
