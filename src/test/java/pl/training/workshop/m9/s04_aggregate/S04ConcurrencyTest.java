package pl.training.workshop.m9.s04_aggregate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

/** Dwie osoby widzą wolne miejsce A1 w tej samej chwili. Test odtwarza przeplot bez wątków, więc jest powtarzalny. */
final class S04ConcurrencyTest {
    @Test
    void step2LosesTheFirstReservation() {
        var repository = new pl.training.workshop.m9.s04_aggregate.step2.ScreeningRepository();
        var forAnna = repository.find("S1");
        var forJan = repository.find("S1");
        forAnna.occupy("anna", List.of("A1"));
        forJan.occupy("jan", List.of("A1"));

        repository.save(forAnna);
        repository.save(forJan);

        // ZASTANE: Anna dostała potwierdzenie, ale miejsce należy do Jana
        assertEquals("jan", repository.find("S1").customerBySeat().get("A1"));
    }

    @Test
    void step3RejectsTheSecondWrite() {
        var repository = new pl.training.workshop.m9.s04_aggregate.step3.ScreeningRepository();
        var forAnna = repository.find("S1");
        var forJan = repository.find("S1");
        forAnna.occupy("anna", List.of("A1"));
        forJan.occupy("jan", List.of("A1"));

        repository.save(forAnna);

        assertThrows(pl.training.workshop.m9.s04_aggregate.step3.ConcurrentChange.class, () -> repository.save(forJan));
        assertEquals("anna", repository.find("S1").customerBySeat().get("A1"));
    }
}
