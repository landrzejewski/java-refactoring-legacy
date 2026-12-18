package pl.training.workshop.m5.s14_reuse.start;

/**
 * Stan wyjściowy sceny s14: konto firmowe.
 *
 * Co jest nie tak: dziedziczy po {@link LoyaltyAccount} tylko po to, by nie pisać drugi raz naliczania
 * punktów. Firma zbiera punkty do rocznego rabatu i nie wymienia ich na bilety, więc odziedziczoną
 * operację blokuje wyjątkiem.
 *
 * Dlaczego to boli: {@code extends} daje nie tylko kod, ale i podtyp. Każdy klient {@code LoyaltyAccount}
 * może dostać ten obiekt i wybuchnąć na {@code redeemFreeTicket()}. Zgodna sygnatura nie dowodzi,
 * że obiekt da się podstawić (zasada podstawienia Liskov).
 *
 * Gdzie patrzeć: czy te dwie klasy mają wspólny kod, czy są wariantami jednego pojęcia? To dwa różne
 * pytania i każde ma inną odpowiedź.
 */
public class CorporateAccount extends LoyaltyAccount {
    public CorporateAccount(String company) {
        super(company);
    }

    @Override
    public boolean redeemFreeTicket() {
        // zapach: podtyp odmawia operacji, którą obiecuje nadtyp
        throw new UnsupportedOperationException("konto firmowe nie wymienia punktów na bilety");
    }
}
