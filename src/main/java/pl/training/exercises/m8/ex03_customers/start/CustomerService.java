package pl.training.exercises.m8.ex03_customers.start;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m8.ex03_customers.CustomerDirectory;
import pl.training.exercises.m8.ex03_customers.CustomerTable;

public class CustomerService implements CustomerDirectory {

    private final CustomerTable table;

    public CustomerService(CustomerTable table) {
        this.table = table;
    }

    @Override
    public String register(String fullName, String email) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Imie i nazwisko sa wymagane");
        }
        String id = table.nextId();
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", id);
        row.put("name", fullName.trim().replaceAll("\\s+", " "));
        row.put("email", email.trim().toLowerCase());
        table.insert(row);
        return id;
    }

    @Override
    public String display(String id) {
        Map<String, String> row = table.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie ma klienta: " + id));
        return format(row);
    }

    @Override
    public String greeting(String id) {
        Map<String, String> row = table.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie ma klienta: " + id));
        String name = row.get("name");
        String first = name.contains(" ") ? name.substring(0, name.indexOf(" ")) : name;
        return "Dzien dobry, " + first + "!";
    }

    @Override
    public List<String> findByLastName(String lastName) {
        List<String> ids = new ArrayList<>();
        if (lastName == null || lastName.isBlank()) {
            return ids;
        }
        for (Map<String, String> row : table.rows()) {
            String name = row.get("name");
            int space = name.indexOf(' ');
            String last = space < 0 ? "" : name.substring(space + 1);
            if (last.equalsIgnoreCase(lastName.trim())) {
                ids.add(row.get("id"));
            }
        }
        return ids;
    }

    @Override
    public List<String> alphabetical() {
        List<Map<String, String>> rows = new ArrayList<>(table.rows());
        rows.sort(Comparator
                .comparing((Map<String, String> r) -> {
                    String n = r.get("name");
                    return n.indexOf(' ') < 0 ? "" : n.substring(n.indexOf(' ') + 1).toLowerCase();
                })
                .thenComparing(r -> {
                    String n = r.get("name");
                    return (n.indexOf(' ') < 0 ? n : n.substring(0, n.indexOf(' '))).toLowerCase();
                }));
        List<String> result = new ArrayList<>();
        for (Map<String, String> row : rows) {
            result.add(format(row));
        }
        return result;
    }

    private String format(Map<String, String> row) {
        String name = row.get("name");
        int space = name.indexOf(' ');
        if (space < 0) {
            return name + " <" + row.get("email") + ">";
        }
        return name.substring(space + 1) + ", " + name.substring(0, space) + " <" + row.get("email") + ">";
    }
}
