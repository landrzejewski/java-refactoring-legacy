package pl.training.workshop.m3.s09_lsp.step1;

import java.util.Set;

/**
 * Krok 1: bez zmian, wciąż dziedziczy po {@link Hall} i wciąż łamie kontrakt {@code reserve}.
 * <p>Ciekawostka sceny: jako {@link SeatMap} ta klasa jest w porządku. Spełnia kontrakt odczytu, co
 * sprawdza {@code S09ContractTest.everySeatMapObeysTheReadContract}. Problemem nie jest więc sala
 * archiwalna, tylko dziedziczenie po typie, którego obietnic nie dotrzymuje. To naprawia krok 2.
 */
public class ReadOnlyHall extends Hall {
    public ReadOnlyHall(int capacity, Set<Integer> taken) {
        super(capacity, taken);
    }

    @Override
    public void reserve(int seat) {
        throw new UnsupportedOperationException("sala archiwalna - tylko do odczytu"); // łamie kontrakt Hall.reserve
    }
}
