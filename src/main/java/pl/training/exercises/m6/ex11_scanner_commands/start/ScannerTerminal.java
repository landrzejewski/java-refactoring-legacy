package pl.training.exercises.m6.ex11_scanner_commands.start;

import java.util.Map;

import pl.training.exercises.m6.ex11_scanner_commands.ScanStation;
import pl.training.exercises.m6.ex11_scanner_commands.Stock;

/**
 * Start: dyspozytor warunkowy skanera. Trzy kody dokładne, jeden kod dokładny z prefiksem {@code ADJ_}
 * i gałąź prefiksowa dla wszystkich pozostałych korekt. Kody porównuje z rozróżnieniem wielkości liter.
 */
public class ScannerTerminal implements ScanStation {
    private final Stock stock;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ScannerTerminal(Stock stock) {
        this.stock = stock;
    }

    @Override
    public String scan(String code, Map<String, String> params) {
        String sku = params.get("sku");
        String location = params.get("location");
        if (code.equals("RECEIVE")) {
            int quantity = Integer.parseInt(params.get("qty"));
            stock.add(sku, location, quantity);
            return "received " + quantity + " " + sku + " @" + location;
        } else if (code.equals("PICK")) {
            int quantity = Integer.parseInt(params.get("qty"));
            int available = stock.quantity(sku, location);
            if (available < quantity) {
                return "error: only " + available + " " + sku + " @" + location;
            }
            stock.remove(sku, location, quantity);
            return "picked " + quantity + " " + sku + " @" + location;
        } else if (code.equals("MOVE")) {
            int quantity = Integer.parseInt(params.get("qty"));
            String target = params.get("to");
            int available = stock.quantity(sku, location);
            if (available < quantity) {
                return "error: only " + available + " " + sku + " @" + location;
            }
            stock.remove(sku, location, quantity);
            stock.add(sku, target, quantity);
            return "moved " + quantity + " " + sku + " " + location + "->" + target;
        } else if (code.equals("ADJ_ZERO")) {
            int current = stock.quantity(sku, location);
            stock.adjust(sku, location, -current, "STOCKTAKE");
            return "zeroed " + sku + " @" + location + " (was " + current + ")";
        } else if (code.startsWith("ADJ_")) {
            int delta = Integer.parseInt(params.get("delta"));
            String reason = code.substring("ADJ_".length());
            stock.adjust(sku, location, delta, reason);
            return "adjusted " + sku + " @" + location + " by " + delta + " (" + reason + ")";
        }
        return "unknown code: " + code;
    }
}
