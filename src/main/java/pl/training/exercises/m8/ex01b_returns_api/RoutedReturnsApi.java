package pl.training.exercises.m8.ex01b_returns_api;

import java.util.List;

/** Punkt przechwycenia z jawną tabelą tras. W start go nie ma - zbuduj go. */
public interface RoutedReturnsApi extends ReturnsApi {
    List<ReturnRoute> routes();

    void routeTo(String operation, String handler);
}
