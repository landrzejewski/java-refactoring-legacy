package pl.training.workshop.m9.s04_layers;

/** Odpowiedź kanału HTTP: kod statusu i treść. */
public record HttpResponse(int status, String body) {
}
