package pl.training.workshop.m4.s04_rename;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Mała „biblioteka” serializacji, działająca jak Jackson ze strategią SNAKE_CASE: klucz to nazwa pola
 * zamieniona na {@code snake_case} ({@code cstNm} -> {@code cst_nm}), chyba że pole ma {@link JsonName}.
 * Czyta pola przez refleksję, więc IDE nie widzi związku między nazwą pola a kluczem. Nie zmieniaj jej -
 * to kod spoza zespołu.
 */
public final class JsonExport {
    private JsonExport() {
    }

    public static String toJson(Object object) {
        if (object == null) {
            return "null";
        }
        Map<String, String> entries = new TreeMap<>();
        for (Field field : object.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            field.setAccessible(true);
            entries.put(keyOf(field), valueOf(field, object));
        }
        return entries.entrySet().stream()
                .map(entry -> "\"" + entry.getKey() + "\":" + entry.getValue())
                .collect(Collectors.joining(",", "{", "}"));
    }

    private static String keyOf(Field field) {
        JsonName name = field.getAnnotation(JsonName.class);
        return name != null ? name.value() : field.getName().replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }

    private static String valueOf(Field field, Object object) {
        try {
            Object value = field.get(object);
            return value instanceof String text ? "\"" + text + "\"" : String.valueOf(value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
