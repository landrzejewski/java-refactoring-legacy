package pl.training.workshop.m6.s10_adapter;

/**
 * Adaptowany (Adaptee) nr 1: biblioteka banku. Przyjmuje dokument XML z kwotą w GROSZACH i odpowiada
 * dokumentem XML. Odmowę sygnalizuje statusem w odpowiedzi, np.
 * {@code <response><status>DECLINED</status><reason>INSUFFICIENT_FUNDS</reason></response>}, a nie wyjątkiem.
 * Kod dostawcy - nie możemy go zmienić.
 */
public interface BankXmlClient {
    String post(String xml);
}
