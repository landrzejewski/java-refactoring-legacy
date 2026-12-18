package pl.training.workshop.m6.s02_polymorphism.start;

import pl.training.workshop.m6.s02_polymorphism.MembershipType;

/** Program lojalnościowy. */
public class LoyaltyService {
    public int pointsMultiplier(Membership membership) {
        // łańcuch if: nowy rodzaj członkostwa dostanie po cichu mnożnik 1, kompilator nic nie powie
        if (membership.getType() == MembershipType.PLUS) {
            return 2;
        } else if (membership.getType() == MembershipType.BUSINESS) {
            return 3;
        }
        return 1;
    }
}
