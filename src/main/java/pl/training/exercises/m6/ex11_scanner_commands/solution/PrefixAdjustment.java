package pl.training.exercises.m6.ex11_scanner_commands.solution;

import java.util.Map;

import pl.training.exercises.m6.ex11_scanner_commands.Stock;

/** Ogniwo 2: korekta z powodem zapisanym w kodzie ({@code ADJ_DAMAGED}). Pyta się go dopiero po kodach dokładnych. */
record PrefixAdjustment(Stock stock) implements ScanHandler {
    private static final String PREFIX = "ADJ_";

    @Override
    public boolean canHandle(String code) {
        return code.startsWith(PREFIX);
    }

    @Override
    public String handle(String code, Map<String, String> params) {
        String sku = params.get("sku");
        String location = params.get("location");
        int delta = Integer.parseInt(params.get("delta"));
        String reason = code.substring(PREFIX.length());
        stock.adjust(sku, location, delta, reason);
        return "adjusted " + sku + " @" + location + " by " + delta + " (" + reason + ")";
    }
}
