package pl.training.exercises.m3.ex04_returns_use_case.solution.adapter;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.exercises.m3.ex04_returns_use_case.ReturnsEndpoint;
import pl.training.exercises.m3.ex04_returns_use_case.solution.core.RequestReturn;

/** Adapter wejściowy: parametry HTTP na wywołanie przypadku użycia, wynik na odpowiedź. */
public class ReturnsServlet implements ReturnsEndpoint {
    private final RequestReturn requestReturn;

    public ReturnsServlet(RequestReturn requestReturn) {
        this.requestReturn = requestReturn;
    }

    @Override
    public String doPost(Map<String, String> params) {
        RequestReturn.Result result = requestReturn.request(params.get("order"), new BigDecimal(params.get("price")),
                Integer.parseInt(params.get("quantity")), Boolean.parseBoolean(params.get("opened")), params.get("address"));
        return "202 " + result.returnId() + " refund " + result.refund() + " pickup " + result.pickup();
    }
}
