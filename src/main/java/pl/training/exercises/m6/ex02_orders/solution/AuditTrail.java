package pl.training.exercises.m6.ex02_orders.solution;

import pl.training.exercises.m6.ex02_orders.AuditLog;

record AuditTrail(AuditLog audit) implements OrderListener {

    @Override
    public void onStatusChanged(StatusChange change) {
        audit.record(change.order().number() + " " + change.from() + " -> " + change.to());
    }
}
