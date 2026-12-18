package pl.training.workshop.m4.s01_extract_method;

/** Miejsce, do którego trafiają linie wydruku (w produkcji drukarka, w testach dziennik zdarzeń). Kontrakt - nie zmieniaj. */
public interface StatementOutput {
    void line(String text);
}
