package pl.training.workshop.m4.s07_encapsulate_field;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * „Biblioteka” serializacji działająca jak domyślny Jackson: klucze to <b>publiczne pola</b> oraz publiczne
 * bezargumentowe metody {@code getX()}/{@code isX()} (klucz {@code x}). Metoda {@code balance()} bez
 * przedrostka {@code get} nie jest widoczna. Nie zmieniaj jej - to kod spoza zespołu.
 */
public final class JsonLikeExport {
    private JsonLikeExport() {
    }

    public static String toJson(Object object) {
        Map<String, Object> entries = new TreeMap<>();
        for (Field field : object.getClass().getFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                entries.put(field.getName(), read(() -> field.get(object)));
            }
        }
        for (Method method : object.getClass().getMethods()) {
            String property = propertyOf(method);
            if (property != null) {
                entries.put(property, read(() -> method.invoke(object)));
            }
        }
        return entries.entrySet().stream()
                .map(entry -> "\"" + entry.getKey() + "\":" + format(entry.getValue()))
                .collect(Collectors.joining(",", "{", "}"));
    }

    private static String propertyOf(Method method) {
        if (Modifier.isStatic(method.getModifiers()) || method.getParameterCount() > 0
                || method.getDeclaringClass() == Object.class) {
            return null;
        }
        String name = method.getName();
        int prefix = name.startsWith("get") ? 3 : name.startsWith("is") ? 2 : 0;
        if (prefix == 0 || name.length() == prefix) {
            return null;
        }
        return Character.toLowerCase(name.charAt(prefix)) + name.substring(prefix + 1);
    }

    private static String format(Object value) {
        return switch (value) {
            case null -> "null";
            case BigDecimal number -> number.toPlainString();
            case Date date -> "\"" + date.toInstant() + "\"";
            case String text -> "\"" + text + "\"";
            default -> String.valueOf(value);
        };
    }

    private interface Reader {
        Object read() throws IllegalAccessException, InvocationTargetException;
    }

    private static Object read(Reader reader) {
        try {
            return reader.read();
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException(e);
        }
    }
}
