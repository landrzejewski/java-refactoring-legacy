package pl.training.exercises.m3.ex04_returns_use_case.solution.adapter;

import pl.training.exercises.m3.ex04_returns_use_case.CourierHttp;
import pl.training.exercises.m3.ex04_returns_use_case.solution.core.CourierPickup;

/** Adapter wyjściowy: zamówienie odbioru przez API HTTP kuriera. */
public class HttpCourierPickup implements CourierPickup {
    private final CourierHttp http;

    public HttpCourierPickup(CourierHttp http) {
        this.http = http;
    }

    @Override
    public String schedule(String address, String returnId) {
        return http.post("/pickups", "address=" + address + "&ref=" + returnId);
    }
}
