package pl.training.exercises.m8.ex01b_returns_api;

/** Reguła kierowania ruchem z właścicielem i warunkiem usunięcia starej obsługi. */
public record ReturnRoute(String operation, String handler, String owner, String removeWhen) {

    public ReturnRoute to(String newHandler) {
        return new ReturnRoute(operation, newHandler, owner, removeWhen);
    }
}
