package pl.training.exercises.m6.ex02_orders;

import org.junit.jupiter.api.Nested;

/** Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe. */
class OrderTest {

    @Nested
    class Start extends OrderContract {
        @Override
        protected OrderDesk desk(Mailer mailer, SmsGateway sms, AuditLog audit) {
            return new pl.training.exercises.m6.ex02_orders.start.Shop(mailer, sms, audit);
        }
    }

    @Nested
    class Solution extends OrderContract {
        @Override
        protected OrderDesk desk(Mailer mailer, SmsGateway sms, AuditLog audit) {
            return new pl.training.exercises.m6.ex02_orders.solution.Shop(mailer, sms, audit);
        }
    }
}
