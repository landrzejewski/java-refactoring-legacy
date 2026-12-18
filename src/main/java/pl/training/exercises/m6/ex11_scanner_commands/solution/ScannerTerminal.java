package pl.training.exercises.m6.ex11_scanner_commands.solution;

import java.util.List;
import java.util.Map;

import pl.training.exercises.m6.ex11_scanner_commands.ScanStation;
import pl.training.exercises.m6.ex11_scanner_commands.Stock;

/**
 * Rozwiązanie: kody dokładne w mapie poleceń, a korekta prefiksowa jako kolejne ogniwo łańcucha.
 * Kolejność ogniw = kolejność warunków w starym kodzie: najpierw kody dokładne (z ADJ_ZERO), potem prefiks.
 */
public class ScannerTerminal implements ScanStation {
    private final List<ScanHandler> chain;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ScannerTerminal(Stock stock) {
        this.chain = List.of(
                new ExactCodes(Map.of(
                        "RECEIVE", new Receive(stock),
                        "PICK", new Pick(stock),
                        "MOVE", new Move(stock),
                        "ADJ_ZERO", new ZeroStock(stock))),
                new PrefixAdjustment(stock));
    }

    @Override
    public String scan(String code, Map<String, String> params) {
        for (ScanHandler handler : chain) {
            if (handler.canHandle(code)) {
                return handler.handle(code, params);
            }
        }
        return "unknown code: " + code;
    }
}
