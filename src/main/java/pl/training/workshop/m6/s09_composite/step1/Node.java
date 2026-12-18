package pl.training.workshop.m6.s09_composite.step1;

/**
 * Komponent (Component) - wspólny interfejs węzłów dokumentu (slajd 6.9).
 *
 * <p>W krokach 1-3 węzeł oddaje swój fragment jako napis, bo raport nadal skleja dokument operatorem
 * {@code +=}. Zapis do jednego bufora pojawi się dopiero w kroku 4.
 */
interface Node {
    String toXml();
}
