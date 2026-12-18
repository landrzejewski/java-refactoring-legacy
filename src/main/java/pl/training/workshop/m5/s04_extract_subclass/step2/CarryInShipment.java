package pl.training.workshop.m5.s04_extract_subclass.step2;

import java.math.BigDecimal;

/**
 * Krok 2: podklasa dla wariantu „wniesienie”. Na razie tylko przekazuje znacznik do klasy bazowej, a metoda
 * fabrykująca {@code Shipment.carryIn(...)} zwraca jej obiekty. Klienci niczego nie zauważają.
 */
public final class CarryInShipment extends Shipment {

    CarryInShipment(String address, BigDecimal weightKg, int floor) {
        super(address, weightKg, true, floor);
    }
}
