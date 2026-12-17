package pl.training.examples.structural.proxy;

import pl.training.examples.structural.proxy.PaymentLoggerProxy;
import pl.training.examples.structural.proxy.PaymentSecurityProxy;
import pl.training.examples.structural.proxy.RemotePaymentsService;

import static java.util.Collections.emptyMap;

public class Application {

    public static void main(String[] args) {
        var paymentsService = new PaymentLoggerProxy(new PaymentSecurityProxy(new RemotePaymentsService()));
        //----------------------------------------------------------------
        paymentsService.pay(emptyMap());
    }

}
