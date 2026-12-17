package pl.training.exercises.m7.ex02_insurance_claim;

import java.util.List;

/** Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody. */
public interface ClaimDesk {

    /** Ocenia zgłoszenie i zapisuje decyzję w dzienniku. */
    ClaimDecision submit(ClaimRequest request);

    /** Dziennik decyzji w kolejności zgłoszeń: "numer-polisy STATUS kwota". */
    List<String> journal();
}
