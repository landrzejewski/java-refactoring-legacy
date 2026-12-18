package pl.training.workshop.m6.s10_adapter.step4;

import pl.training.workshop.m6.s10_adapter.BankXmlClient;
import pl.training.workshop.m6.s10_adapter.PayApi;
import pl.training.workshop.m6.s10_adapter.Provider;

/**
 * Jedyne miejsce wyboru adaptera (slajd 6.10, krok 3 mechaniki). Nowy dostawca to nowy adapter i jedna
 * zmiana tutaj.
 *
 * <p>Warunek celowo zostaje {@code provider == BANK_XML ? ... : ...}, a nie {@code switch (provider)}:
 * stary kod kierował każdą inną wartość - także {@code null} z niepełnej konfiguracji - do PayApi.
 * {@code switch} na {@code null} rzuca {@link NullPointerException}, czyli zmienia zachowanie.
 */
final class PaymentGateways {
    private PaymentGateways() {
    }

    static PaymentGateway forProvider(Provider provider, BankXmlClient bankXml, PayApi payApi) {
        return provider == Provider.BANK_XML ? new BankXmlGateway(bankXml) : new PayApiGateway(payApi);
    }
}
