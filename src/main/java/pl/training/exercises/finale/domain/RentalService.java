package pl.training.exercises.finale.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.finale.infra.RentalRow;
import pl.training.exercises.finale.infra.RentalTable;
import pl.training.exercises.finale.infra.SmsGateway;

public final class RentalService implements RentalOperations {
    private final RentalTable table = new RentalTable();
    private final SmsGateway sms = new SmsGateway("sms.operator.pl", 8443);
    private final ChargeCalculator charges = new ChargeCalculator();
    private final DiscountPolicyRegistry discounts = new DiscountPolicyRegistry();
    private final ReceiptPrinter printer = new ReceiptPrinter();
    private final RentalNumbers numbers = new RentalNumbers();
    private final List<EquipmentPool> pools;

    public RentalService(List<EquipmentPool> pools) {
        this.pools = pools;
    }

    @Override
    public String rent(Map<String, String> request) {
        String result;
        String phone = request.get("phone");
        boolean phoneNotValid = phone == null || !phone.matches("\\d{9}");
        if (!phoneNotValid) {
            int days = Integer.parseInt(request.getOrDefault("days", "1"));
            if (!(days < 1)) {
                String equipment = request.getOrDefault("equipment", "BIKE");
                EquipmentPool pool = findPool(equipment);
                if (!(pool == null)) {
                    if (pool.available() != 0) {
                        boolean insured = "tak".equals(request.get("insurance"));

                        BigDecimal price = switch (equipment) {
                            case "BIKE" -> new BigDecimal("60.00");
                            case "EBIKE" -> new BigDecimal("120.00");
                            case "KAYAK" -> new BigDecimal("80.00");
                            default -> throw new IllegalArgumentException("brak ceny: " + equipment);
                        };
                        price = price.multiply(BigDecimal.valueOf(days));
                        Map<String, Object> context = new HashMap<>();
                        context.put("equipment", equipment);
                        context.put("days", days);
                        context.put("phone", phone);
                        for (DiscountPolicy policy : discounts.resolve("long-rental")) {
                            if (policy.supports(context)) {
                                price = policy.apply(context, price);
                            }
                        }
                        if (insured) {
                            price = price.add(new BigDecimal("5.00").multiply(BigDecimal.valueOf(days)));
                        }
                        price = price.setScale(2, RoundingMode.HALF_UP);
                        BigDecimal deposit = charges.charge(equipment, 1, true, false, insured);

                        pool.reserve();
                        Rental rental = new Rental();
                        rental.setId(numbers.next());
                        rental.setPhone(phone);
                        rental.setEquipment(equipment);
                        rental.setDays(days);
                        rental.setStart(LocalDate.parse(request.get("start")));
                        rental.setInsured(insured);
                        rental.setCharged(price);
                        rental.setStatus("ACTIVE");
                        table.insert(toRow(rental));

                        String reply = sms.send("AT+CMGS=\"+48" + phone + "\"\r"
                                + "Wypozyczenie " + rental.getId() + ", zwrot do " + rental.getStart().plusDays(days) + "\u001A");
                        printer.selectRental(rental);
                        printer.title("wypozyczenie");
                        printer.amount(price.add(deposit));
                        result = "201 " + printer.print() + " (w tym kaucja " + deposit + ")"
                                + (reply.startsWith("+CMGS") ? "" : " - SMS niewyslany");
                    } else {
                        result = "409 brak sprzetu";
                    }
                } else {
                    result = "400 nieznany sprzet";
                }
            } else {
                result = "400 niepoprawna liczba dni";
            }
        } else {
            result = "400 niepoprawny telefon";
        }
        return result;
    }

    @Override
    public String giveBack(String rentalId, LocalDate returned) {
        RentalRow row = table.select(rentalId);
        if (row == null) {
            return "404 brak wypozyczenia " + rentalId;
        }
        Rental rental = fromRow(row);
        if (!rental.getStatus().equals("ACTIVE")) {
            return "409 juz zwrocone " + rentalId;
        }
        int used = (int) Math.max(1, ChronoUnit.DAYS.between(rental.getStart(), returned));
        BigDecimal settlement = charges.charge(rental.getEquipment(), 1, true, false, rental.isInsured());

        if (used < rental.getDays()) {
            // należność za faktycznie wykorzystane dni
            double daily = 60;
            if (rental.getEquipment().equals("KAYAK")) {
                daily = 80;
            } else if (rental.getEquipment().equals("EBIKE")) {
                daily = 120;
            }
            double due = daily * used;
            if (used > 6) {
                due -= due / 10;
            }
            if (rental.isInsured()) {
                due += 5 * used;
            }
            BigDecimal dueAmount = BigDecimal.valueOf(due).setScale(2, RoundingMode.HALF_UP);
            settlement = settlement.add(rental.getCharged().subtract(dueAmount));
            rental.setCharged(dueAmount);
        } else if (used > rental.getDays()) {
            BigDecimal fee = charges.charge(rental.getEquipment(), used - rental.getDays(), false, true, false);
            settlement = settlement.subtract(fee);
            rental.setCharged(rental.getCharged().add(fee));
        }

        rental.setDays(used);
        rental.setStatus("RETURNED");
        table.update(toRow(rental));
        findPool(rental.getEquipment()).giveBack();

        printer.selectRental(rental);
        printer.title(settlement.signum() < 0 ? "doplata" : "zwrot");
        printer.amount(settlement.abs());
        return "200 " + printer.print();
    }

    @Override
    public String importFromPartner(String line) {
        String[] columns = line.split(";");
        Rental rental = new Rental();
        rental.setId(numbers.next());
        rental.setPhone(columns[0]);
        rental.setEquipment(columns[1]);
        rental.setDays(Integer.parseInt(columns[2]));
        rental.setStart(LocalDate.parse(columns[3]));
        rental.setCharged(new BigDecimal(columns[4]));
        rental.setStatus("RETURNED");
        table.insert(toRow(rental));
        return "zaimportowano " + rental.getId();
    }

    @Override
    public void addEquipment(String equipment, int count) {
        findPool(equipment).add(count);
    }

    @Override
    public String availability() {
        List<String> lines = new ArrayList<>();
        for (EquipmentPool pool : pools) {
            String label = switch (pool.equipment()) {
                case "BIKE" -> "rower";
                case "EBIKE" -> "rower elektryczny";
                case "KAYAK" -> "kajak";
                default -> pool.equipment();
            };
            lines.add(label + (pool instanceof RepairPool
                    ? " w serwisie: " + pool.total()
                    : ": " + pool.available() + "/" + pool.total()));
        }
        return String.join(", ", lines);
    }

    @Override
    public String dailyReport() {
        return new DailyReport().render(table.selectAll().stream().map(this::fromRow).toList());
    }

    private EquipmentPool findPool(String equipment) {
        for (EquipmentPool pool : pools) {
            if (pool.equipment().equals(equipment)) {
                return pool;
            }
        }
        return null;
    }

    private RentalRow toRow(Rental rental) {
        return new RentalRow(rental.getId(), rental.getPhone(), rental.getEquipment(), rental.getDays(),
                Date.valueOf(rental.getStart()), rental.isInsured() ? 1 : 0, rental.getCharged(), rental.getStatus());
    }

    private Rental fromRow(RentalRow row) {
        Rental rental = new Rental();
        rental.setId(row.id());
        rental.setPhone(row.phone());
        rental.setEquipment(row.equipment());
        rental.setDays(row.days());
        rental.setStart(row.startDate().toLocalDate());
        rental.setInsured(row.insured() == 1);
        rental.setCharged(row.charged());
        rental.setStatus(row.status());
        return rental;
    }
}
