package pl.training.exercises.m6.ex07_returns_state.solution;

import pl.training.exercises.m6.ex07_returns_state.ReturnStatus;

/**
 * Stany zgłoszenia zwrotu. Każdy stan nadpisuje tylko dozwolone przejścia, a domyślna operacja zgłasza
 * błąd z komunikatem takim jak w start. Tabela przejść czytana z kodu:
 * REQUESTED: approve, reject · APPROVED: reject, receive · RECEIVED: refund · REJECTED, REFUNDED: nic.
 */
enum ReturnState {
    REQUESTED {
        @Override
        ReturnState approve(ReturnRequest request) {
            return APPROVED;
        }

        @Override
        ReturnState reject(ReturnRequest request, String reason) {
            request.recordRejection(reason);
            return REJECTED;
        }
    },
    APPROVED {
        @Override
        ReturnState reject(ReturnRequest request, String reason) {
            request.recordRejection(reason);
            return REJECTED;
        }

        @Override
        ReturnState receive(ReturnRequest request) {
            return RECEIVED;
        }
    },
    RECEIVED {
        @Override
        ReturnState refund(ReturnRequest request) {
            request.payBack(); // najpierw bramka: wyjątek zostawia zgłoszenie w RECEIVED
            return REFUNDED;
        }
    },
    REJECTED,
    REFUNDED;

    ReturnState approve(ReturnRequest request) {
        throw invalid(request, "approve");
    }

    ReturnState reject(ReturnRequest request, String reason) {
        throw invalid(request, "reject");
    }

    ReturnState receive(ReturnRequest request) {
        throw invalid(request, "receive");
    }

    ReturnState refund(ReturnRequest request) {
        throw invalid(request, "refund");
    }

    ReturnStatus status() {
        return ReturnStatus.valueOf(name());
    }

    private IllegalStateException invalid(ReturnRequest request, String operation) {
        return new IllegalStateException("return " + request.id() + ": cannot " + operation + " when " + this);
    }
}
