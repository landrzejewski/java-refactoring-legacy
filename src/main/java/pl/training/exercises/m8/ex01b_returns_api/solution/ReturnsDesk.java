package pl.training.exercises.m8.ex01b_returns_api.solution;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Optional;

import pl.training.exercises.m8.ex01b_returns_api.ReturnRow;
import pl.training.exercises.m8.ex01b_returns_api.ReturnsApi;
import pl.training.exercises.m8.ex01b_returns_api.ReturnsDatabase;
import pl.training.exercises.m8.ex01b_returns_api.ReturnsRequest;

/** Stary dział zwrotów: wszystkie operacje w jednej klasie, odpowiedzi sklejane ręcznie. */
public class ReturnsDesk implements ReturnsApi {
    private static final DateTimeFormatter PL_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final ReturnsDatabase db;
    private final Clock clock;

    public ReturnsDesk(ReturnsDatabase db, Clock clock) {
        this.db = db;
        this.clock = clock;
    }

    @Override
    public String handle(ReturnsRequest request) {
        db.logAccess("legacy", request.operation());
        String op = request.operation();
        if (op.equals("registerReturn")) {
            LocalDate today = LocalDate.now(clock);
            LocalDate delivered = LocalDate.parse(request.param("deliveredOn"));
            if (ChronoUnit.DAYS.between(delivered, today) > 30) {
                return "ERR return window closed";
            }
            String id = db.nextReturnId();
            db.save(new ReturnRow(id, request.param("order"), new BigDecimal(request.param("amount")), today, "REGISTERED"));
            return "OK " + id + " " + today.format(PL_DATE);
        }
        if (op.equals("returnStatus")) {
            Optional<ReturnRow> r = db.find(request.param("id"));
            if (r.isEmpty()) {
                return "ERR unknown return " + request.param("id");
            }
            return r.get().id() + ";" + r.get().status() + ";"
                    + String.format(Locale.ROOT, "%.2f", r.get().amount().doubleValue()) + ";"
                    + r.get().registeredOn().format(PL_DATE);
        }
        if (op.equals("refundReturn")) {
            Optional<ReturnRow> r = db.find(request.param("id"));
            if (r.isEmpty()) {
                return "ERR unknown return " + request.param("id");
            }
            if (!r.get().status().equals("REGISTERED")) {
                return "ERR cannot refund " + request.param("id");
            }
            db.save(r.get().withStatus("REFUNDED"));
            return "OK";
        }
        return "ERR unknown operation " + op;
    }
}
