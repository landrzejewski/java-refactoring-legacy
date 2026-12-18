package pl.training.exercises.m6.ex11_scanner_commands.solution;

import java.util.Map;

import pl.training.exercises.m6.ex11_scanner_commands.Stock;

/** Zerowanie przy inwentaryzacji. Kod ADJ_ZERO pasuje też do prefiksu ADJ_, więc musi wygrać jako kod dokładny. */
record ZeroStock(Stock stock) implements ScanCommand {
    @Override
    public String execute(Map<String, String> params) {
        String sku = params.get("sku");
        String location = params.get("location");
        int current = stock.quantity(sku, location);
        stock.adjust(sku, location, -current, "STOCKTAKE");
        return "zeroed " + sku + " @" + location + " (was " + current + ")";
    }
}
