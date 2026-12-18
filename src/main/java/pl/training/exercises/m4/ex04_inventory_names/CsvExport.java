package pl.training.exercises.m4.ex04_inventory_names;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * „Biblioteka” CSV spoza zespołu: kolumny to pola klasy wiersza (nazwa pola albo {@link CsvColumn}),
 * posortowane alfabetycznie, separator {@code ;}. Czyta pola przez refleksję. Nie zmieniaj.
 */
public final class CsvExport {
    private CsvExport() {
    }

    public static String toCsv(Class<?> rowType, List<?> rows) {
        List<Field> columns = Stream.of(rowType.getDeclaredFields())
                .filter(field -> !Modifier.isStatic(field.getModifiers()))
                .sorted(Comparator.comparing(CsvExport::columnName))
                .toList();
        columns.forEach(field -> field.setAccessible(true));
        StringBuilder csv = new StringBuilder(columns.stream().map(CsvExport::columnName).collect(Collectors.joining(";")));
        for (Object row : rows) {
            csv.append('\n').append(columns.stream().map(field -> valueOf(field, row)).collect(Collectors.joining(";")));
        }
        return csv.toString();
    }

    private static String columnName(Field field) {
        CsvColumn column = field.getAnnotation(CsvColumn.class);
        return column != null ? column.value() : field.getName();
    }

    private static String valueOf(Field field, Object row) {
        try {
            return String.valueOf(field.get(row));
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
