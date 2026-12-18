package pl.training.workshop.m5.s05_extractsubclass.step3;

/**
 * Krok 3 sceny s05: najpierw zachowanie, potem stan (ta sama kolejność co w Push Down ze sceny s03).
 *
 * Co się zmieniło: override {@code describe()} dokleja do opisu bazy informację o premierze i gościu,
 * a pole {@code guest} przyszło tu z bazy. Opis jest identyczny jak wcześniej.
 *
 * Uwaga: fabryka nie sprawdza, czy gość nie jest {@code null}. Klient {@code Programme} i tak wybiera
 * premierę tylko wtedy, gdy gość jest podany.
 */
public final class PremiereScreening extends Screening {
    private final String guest;

    PremiereScreening(String title, String format, String guest) {
        super(title, format, true);
        this.guest = guest;
    }

    @Override
    public String describe() {
        // przeniesione w kroku 3 z gałęzi if (premiere) w Screening.describe()
        return super.describe() + " - premiera, gość: " + guest;
    }
}
