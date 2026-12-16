package pl.training.workshop.m9.s01_packagebymodule.start.service;

import pl.training.workshop.m9.s01_packagebymodule.start.repository.LoyaltyRepository;

public final class LoyaltyService {
    private final LoyaltyRepository points;

    public LoyaltyService(LoyaltyRepository points) {
        this.points = points;
    }

    public int points(String email) {
        return points.find(email);
    }
}
