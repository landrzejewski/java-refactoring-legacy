package pl.training.exercises.m7.ex08_gift_card_contract.solution;

import static pl.training.exercises.m7.ex08_gift_card_contract.solution.Contracts.ensure;
import static pl.training.exercises.m7.ex08_gift_card_contract.solution.Contracts.require;

import java.math.BigDecimal;

import pl.training.exercises.m7.ex08_gift_card_contract.GiftCardOperations;
import pl.training.exercises.m7.ex08_gift_card_contract.InsufficientFunds;
import pl.training.exercises.m7.ex08_gift_card_contract.Money;

/**
 * Rozwiązanie: kontrole w kolejności ze slajdu 7.8.
 * <ol>
 *   <li>Warunki wstępne (osobny commit, zmiana zachowania): kwota dodatnia, waluta karty.</li>
 *   <li>Przewidziany wynik: za mało środków to {@link InsufficientFunds}, saldo bez zmian.</li>
 *   <li>Niezmiennik nowego stanu przed przypisaniem: saldo nieujemne.</li>
 *   <li>Warunek końcowy po przypisaniu: saldo spadło dokładnie o kwotę.</li>
 * </ol>
 */
public class GiftCard implements GiftCardOperations {
    private final String code;
    private Money balance;

    public GiftCard(String code, Money initialBalance) {
        this.code = code;
        this.balance = initialBalance;
    }

    @Override
    public void charge(Money amount) {
        require(amount.amount().signum() > 0, "amount must be positive");
        require(amount.currency().equals(balance.currency()), "currency must be " + balance.currency());
        if (amount.amount().compareTo(balance.amount()) > 0) {
            throw new InsufficientFunds(code, balance, amount);
        }
        BigDecimal previous = balance.amount();
        BigDecimal next = previous.subtract(amount.amount());
        ensure(next.signum() >= 0, "balance must not be negative");
        balance = new Money(next, balance.currency());
        ensure(balance.amount().compareTo(previous.subtract(amount.amount())) == 0, "balance must drop by amount");
    }

    @Override
    public Money balance() {
        return balance;
    }
}
