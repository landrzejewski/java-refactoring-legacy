package pl.training.exercises.m3.ex02_library;

import java.time.LocalDate;

/**
 * Wypożyczenie - część kontraktu ćwiczenia. Nie zmieniaj tego typu: korzystają z niego testy.
 *
 * @param mediaType kod typu z systemu katalogowego: "BOOK", "AUDIOBOOK", "MAGAZINE" albo "FILM"
 */
public record Loan(String reader, String title, String mediaType, LocalDate borrowed) {
}
