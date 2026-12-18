package pl.training.workshop.m6.s10_adapter.step2;

import java.math.BigDecimal;

import pl.training.workshop.m6.s10_adapter.BankXmlClient;

/**
 * Adapter obiektowy na bibliotekę banku: implementuje cel {@link PaymentGateway}, a każde wywołanie tłumaczy
 * na wywołanie adaptowanego {@link BankXmlClient}.
 *
 * <p>Tłumaczenie obejmuje jednostki (złote -> grosze), precyzję i sposób zgłaszania odmowy (status w XML ->
 * {@link PaymentResult#declined}). Precyzja zostaje jak w starym kodzie: kwota z trzema miejscami po przecinku
 * kończy się {@link ArithmeticException} z {@code longValueExact}, zanim cokolwiek trafi do banku.
 */
record BankXmlGateway(BankXmlClient bankXml) implements PaymentGateway {
    @Override
    public PaymentResult charge(String orderId, BigDecimal amount) {
        long grosze = amount.movePointRight(2).longValueExact();
        String response = bankXml.post("<charge><order>" + orderId + "</order><amount>" + grosze
                + "</amount><currency>PLN</currency></charge>");
        if (response.contains("<status>OK</status>")) {
            return PaymentResult.approved();
        }
        int start = response.indexOf("<reason>");
        int end = response.indexOf("</reason>");
        String reason = start >= 0 && end > start ? response.substring(start + "<reason>".length(), end) : "unknown";
        return PaymentResult.declined(reason);
    }
}
