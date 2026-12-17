package pl.training.exercises.m3.ex03_shop_checkout.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m3.ex03_shop_checkout.CheckoutEndpoint;
import pl.training.exercises.m3.ex03_shop_checkout.Database;
import pl.training.exercises.m3.ex03_shop_checkout.MailServer;

public class CheckoutController implements CheckoutEndpoint {

    private final Database db;
    private final MailServer mail;

    public CheckoutController(Database db, MailServer mail) {
        this.db = db;
        this.mail = mail;
    }

    @Override
    public String handle(Map<String, String> request) {
        String email = request.get("email");
        if (email == null || !email.contains("@")) {
            return "400 Niepoprawny email";
        }
        String items = request.get("items");
        if (items == null || items.isBlank()) {
            return "400 Pusty koszyk";
        }
        List<String> skus = new ArrayList<>();
        List<Integer> quantities = new ArrayList<>();
        for (String item : items.split(",")) {
            String[] parts = item.split(":");
            String qtyText = parts.length > 1 ? parts[1].trim() : "";
            int qty;
            try {
                qty = Integer.parseInt(qtyText);
            } catch (NumberFormatException e) {
                return "400 Niepoprawna ilosc: " + qtyText;
            }
            if (qty < 1) {
                return "400 Niepoprawna ilosc: " + qtyText;
            }
            skus.add(parts[0].trim());
            quantities.add(qty);
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        int count = 0;
        StringBuilder lines = new StringBuilder();
        for (int i = 0; i < skus.size(); i++) {
            Object[] row = db.selectById("products", skus.get(i));
            if (row == null) {
                return "404 Brak produktu " + skus.get(i);
            }
            BigDecimal value = ((BigDecimal) row[2]).multiply(BigDecimal.valueOf(quantities.get(i)));
            subtotal = subtotal.add(value);
            count += quantities.get(i);
            lines.append(row[1]).append(" x").append(quantities.get(i)).append(" ").append(value).append("\n");
        }

        BigDecimal discount = new BigDecimal("0.00");
        if (subtotal.compareTo(new BigDecimal("300.00")) >= 0) {
            discount = subtotal.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal shipping = subtotal.compareTo(new BigDecimal("150.00")) >= 0
                ? new BigDecimal("0.00") : new BigDecimal("14.99");
        BigDecimal total = subtotal.subtract(discount).add(shipping);

        String number = "ZAM-" + db.nextId("orders");
        db.insert("orders", number, email, count, total);

        mail.send("sklep@example.com", email, "Potwierdzenie zamowienia " + number,
                "Dziekujemy za zamowienie " + number + "\n"
                        + lines
                        + "Wartosc: " + subtotal + "\n"
                        + "Rabat: " + discount + "\n"
                        + "Dostawa: " + shipping + "\n"
                        + "Do zaplaty: " + total + "\n");
        return "201 " + number + " " + total;
    }
}
