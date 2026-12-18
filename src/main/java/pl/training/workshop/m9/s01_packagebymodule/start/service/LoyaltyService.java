package pl.training.workshop.m9.s01_packagebymodule.start.service;

import pl.training.workshop.m9.s01_packagebymodule.start.repository.LoyaltyRepository;

/**
 * Program lojalnościowy w wersji „tylko odczyt”. Reguła naliczania punktów, której jest właścicielem
 * biznesowym, mieszka gdzie indziej.
 */
public final class LoyaltyService {
    private final LoyaltyRepository points;

    public LoyaltyService(LoyaltyRepository points) {
        this.points = points;
    }

    public int points(String email) {
        return points.find(email);
    }
}
