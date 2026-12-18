package pl.training.exercises.m9.ex05_carrier_acl.start;

import pl.training.exercises.m9.ex05_carrier_acl.CarrierEvent;

/** Teksty powiadomień: wybierane wprost po kodach przewoźnika. */
class CustomerMessages {
    String messageFor(CarrierEvent event) {
        if (event == null) {
            return "Paczka czeka na odbiór przez kuriera";
        }
        switch (event.code()) {
            case "OFD":
                return "Kurier doręczy paczkę dzisiaj";
            case "DLV":
                return "Paczka doręczona";
            case "DLP":
                return "Paczka czeka w paczkomacie";
            case "EXC":
                return "Nieudana próba doręczenia, kurier spróbuje ponownie";
            case "RTS":
                return "Paczka wraca do sklepu";
            default:
                return "Paczka w drodze";
        }
    }
}
