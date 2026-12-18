package pl.training.exercises.m9.ex05_carrier_acl.solution;

/** Teksty powiadomień według naszego stanu przesyłki. */
class CustomerMessages {
    String messageFor(TrackingUpdate update) {
        if (update == null) {
            return "Paczka czeka na odbiór przez kuriera";
        }
        return switch (update.status()) {
            case IN_TRANSIT -> "Paczka w drodze";
            case OUT_FOR_DELIVERY -> "Kurier doręczy paczkę dzisiaj";
            case DELIVERED -> "Paczka doręczona";
            case IN_PARCEL_LOCKER -> "Paczka czeka w paczkomacie";
            case DELIVERY_FAILED -> "Nieudana próba doręczenia, kurier spróbuje ponownie";
            case RETURNING -> "Paczka wraca do sklepu";
        };
    }
}
