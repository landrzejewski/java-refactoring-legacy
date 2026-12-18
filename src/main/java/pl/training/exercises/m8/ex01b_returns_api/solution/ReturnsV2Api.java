package pl.training.exercises.m8.ex01b_returns_api.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import pl.training.exercises.m8.ex01b_returns_api.ReturnRow;
import pl.training.exercises.m8.ex01b_returns_api.ReturnsApi;
import pl.training.exercises.m8.ex01b_returns_api.ReturnsDatabase;
import pl.training.exercises.m8.ex01b_returns_api.ReturnsRequest;

/**
 * Nowa obsługa zwrotów: przejęte rejestrowanie i status. Zachowuje format starego systemu (data
 * {@code dd.MM.yyyy}, kwota z dwoma miejscami) i jego okno zwrotu (30 dni włącznie).
 */
final class ReturnsV2Api implements ReturnsApi {
    /** Format daty, który parsuje aplikacja obsługi klienta - kontrakt, nie ISO. */
    private static final DateTimeFormatter CLIENT_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final long RETURN_WINDOW_DAYS = 30;

    private final ReturnsDatabase db;
    private final Clock clock;

    ReturnsV2Api(ReturnsDatabase db, Clock clock) {
        this.db = db;
        this.clock = clock;
    }

    @Override
    public String handle(ReturnsRequest request) {
        db.logAccess("returns-v2", request.operation());
        return switch (request.operation()) {
            case "registerReturn" -> register(request);
            case "returnStatus" -> status(request);
            default -> "ERR unknown operation " + request.operation();
        };
    }

    private String register(ReturnsRequest request) {
        LocalDate today = LocalDate.now(clock);
        LocalDate deliveredOn = LocalDate.parse(request.param("deliveredOn"));
        if (ChronoUnit.DAYS.between(deliveredOn, today) > RETURN_WINDOW_DAYS) {
            return "ERR return window closed";
        }
        String id = db.nextReturnId();
        db.save(new ReturnRow(id, request.param("order"), new BigDecimal(request.param("amount")), today, "REGISTERED"));
        return "OK " + id + " " + today.format(CLIENT_DATE);
    }

    private String status(ReturnsRequest request) {
        Optional<ReturnRow> row = db.find(request.param("id"));
        if (row.isEmpty()) {
            return "ERR unknown return " + request.param("id");
        }
        ReturnRow r = row.get();
        return r.id() + ";" + r.status() + ";" + r.amount().setScale(2, RoundingMode.HALF_UP).toPlainString()
                + ";" + r.registeredOn().format(CLIENT_DATE);
    }
}
