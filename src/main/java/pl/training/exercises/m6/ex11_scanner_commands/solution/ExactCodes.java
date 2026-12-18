package pl.training.exercises.m6.ex11_scanner_commands.solution;

import java.util.Map;

/** Ogniwo 1: kody dokładne w mapie poleceń. Mapa wystarcza, bo kody są unikalne i porównywane przez equals. */
record ExactCodes(Map<String, ScanCommand> commands) implements ScanHandler {
    @Override
    public boolean canHandle(String code) {
        return commands.containsKey(code); // Map.of: null -> NullPointerException, jak code.equals(...) w start
    }

    @Override
    public String handle(String code, Map<String, String> params) {
        return commands.get(code).execute(params);
    }
}
