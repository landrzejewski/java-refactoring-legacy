package pl.training.workshop.m8.s04_shadowlimits.step2;

import pl.training.workshop.m8.s04_shadowlimits.Infrastructure;
import pl.training.workshop.shared.Money;

/**
 * Krok 2 (bez zmian od kroku 1): adapter portu na prawdziwą infrastrukturę. W tym kroku nikt go
 * nie używa - przyda się, gdy nowa ścieżka stanie się autorytatywna.
 */
public final class RealEffects implements Effects {
    private final Infrastructure infra;

    public RealEffects(Infrastructure infra) {
        this.infra = infra;
    }

    @Override
    public void sendMail(String to, String text) {
        infra.sendMail(to, text);
    }

    @Override
    public void charge(String card, Money amount) {
        infra.charge(card, amount);
    }

    @Override
    public void save(String row) {
        infra.save(row);
    }
}
