package pl.training.exercises.m6.ex11_scanner_commands.solution;

import java.util.Map;

import pl.training.exercises.m6.ex11_scanner_commands.Stock;

record Pick(Stock stock) implements ScanCommand {
    @Override
    public String execute(Map<String, String> params) {
        String sku = params.get("sku");
        String location = params.get("location");
        int quantity = Integer.parseInt(params.get("qty"));
        int available = stock.quantity(sku, location);
        if (available < quantity) {
            return "error: only " + available + " " + sku + " @" + location;
        }
        stock.remove(sku, location, quantity);
        return "picked " + quantity + " " + sku + " @" + location;
    }
}
