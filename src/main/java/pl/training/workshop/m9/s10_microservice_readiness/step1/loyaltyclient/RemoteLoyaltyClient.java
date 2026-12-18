package pl.training.workshop.m9.s10_microservice_readiness.step1.loyaltyclient;

import java.math.BigDecimal;

import pl.training.workshop.m9.s10_microservice_readiness.AwardResult;
import pl.training.workshop.m9.s10_microservice_readiness.LoyaltyPort;
import pl.training.workshop.m9.s10_microservice_readiness.LoyaltyProtocol;
import pl.training.workshop.m9.s10_microservice_readiness.Transport;

/**
 * Krok 1: zdalny klient usługi lojalności za tym samym portem co moduł w procesie. Rozmawia z usługą wyłącznie
 * językiem opublikowanym ({@link LoyaltyProtocol}) - nie zna tabel ani klas modułu lojalności.
 *
 * <p>Wersja naiwna, zakłada, że „sieć jest niezawodna” i „opóźnienie jest zerowe”: czeka bez limitu czasu,
 * a awaria transportu przerywa płatność (slajd 9.10, błędne założenia systemów rozproszonych).
 * Ruch jeszcze tu nie płynie - {@code ShopApp} nadal używa modułu w procesie.
 */
public class RemoteLoyaltyClient implements LoyaltyPort {
    private final Transport transport;

    public RemoteLoyaltyClient(Transport transport) {
        this.transport = transport;
    }

    @Override
    public AwardResult award(String orderId, String customerId, BigDecimal total) {
        String response = transport.send(LoyaltyProtocol.award(LoyaltyProtocol.NO_KEY, customerId, total),
                Transport.NO_TIMEOUT);
        return AwardResult.awarded(LoyaltyProtocol.parsePoints(response));
    }

    @Override
    public int quote(String customerId, BigDecimal total) {
        return LoyaltyProtocol.parsePoints(transport.send(LoyaltyProtocol.quote(customerId, total), Transport.NO_TIMEOUT));
    }
}
