package pl.training.exercises.m9.ex03_billing_events;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Kontrola zależności między modułami. Każdy bezpośredni podpakiet {@link #modulesRoot()} to moduł.
 * Zależność to użycie typu z innego modułu w polu, konstruktorze, metodzie albo nadtypie klasy,
 * odczytane przez refleksję ze skompilowanych klas.
 */
abstract class BillingBoundaries {

    /** Pakiet, w którym leżą moduły, np. "...ex03_billing_events.solution". */
    protected abstract String modulesRoot();

    @Test
    void billingDoesNotKnowWhoListens() {
        Set<String> used = dependencies().getOrDefault("billing", Set.of());

        assertTrue(!used.contains("loyalty") && !used.contains("notifications"),
                "rozliczenia zależą od odbiorców: " + used);
    }

    @Test
    void modulesHaveNoCycles() {
        Map<String, Set<String>> dependencies = dependencies();
        List<String> cycles = new ArrayList<>();
        for (String module : dependencies.keySet()) {
            for (String used : dependencies.get(module)) {
                if (reaches(dependencies, used, module, new HashSet<>())) {
                    cycles.add(module + " -> " + used + " -> ... -> " + module);
                }
            }
        }

        assertTrue(cycles.isEmpty(), "cykle zależności między modułami: " + cycles);
    }

    private static boolean reaches(Map<String, Set<String>> dependencies, String from, String target, Set<String> visited) {
        if (from.equals(target)) {
            return true;
        }
        if (!visited.add(from)) {
            return false;
        }
        for (String next : dependencies.getOrDefault(from, Set.of())) {
            if (reaches(dependencies, next, target, visited)) {
                return true;
            }
        }
        return false;
    }

    /** Moduł -> moduły, których typów używa. */
    private Map<String, Set<String>> dependencies() {
        Map<String, Set<String>> dependencies = new TreeMap<>();
        for (Class<?> type : classesUnder(modulesRoot())) {
            String module = moduleOf(type);
            if (module == null) {
                continue;
            }
            Set<String> used = dependencies.computeIfAbsent(module, name -> new TreeSet<>());
            for (Class<?> usedType : typesUsedBy(type)) {
                String usedModule = moduleOf(usedType);
                if (usedModule != null && !usedModule.equals(module)) {
                    used.add(usedModule);
                }
            }
        }
        assertTrue(dependencies.keySet().containsAll(Set.of("billing", "loyalty", "notifications")),
                "w " + modulesRoot() + " brakuje modułów billing, loyalty, notifications: " + dependencies.keySet());
        return dependencies;
    }

    private String moduleOf(Class<?> type) {
        String name = type.getPackageName();
        if (!name.startsWith(modulesRoot() + ".")) {
            return null;
        }
        return name.substring(modulesRoot().length() + 1).split("\\.")[0];
    }

    private static Set<Class<?>> typesUsedBy(Class<?> type) {
        Set<Class<?>> used = new HashSet<>();
        collect(type.getGenericSuperclass(), used);
        for (Type implemented : type.getGenericInterfaces()) {
            collect(implemented, used);
        }
        for (Field field : type.getDeclaredFields()) {
            collect(field.getGenericType(), used);
        }
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            for (Type parameter : constructor.getGenericParameterTypes()) {
                collect(parameter, used);
            }
        }
        for (Method method : type.getDeclaredMethods()) {
            collect(method.getGenericReturnType(), used);
            for (Type parameter : method.getGenericParameterTypes()) {
                collect(parameter, used);
            }
        }
        return used;
    }

    private static List<Class<?>> classesUnder(String rootPackage) {
        ClassLoader loader = BillingBoundaries.class.getClassLoader();
        List<Class<?>> classes = new ArrayList<>();
        try {
            for (URL url : Collections.list(loader.getResources(rootPackage.replace('.', '/')))) {
                if (!"file".equals(url.getProtocol())) {
                    continue;
                }
                Path directory = Path.of(url.toURI());
                try (Stream<Path> files = Files.walk(directory)) {
                    for (Path file : files.filter(path -> path.toString().endsWith(".class")).toList()) {
                        String relative = directory.relativize(file).toString();
                        String name = rootPackage + "." + relative.substring(0, relative.length() - ".class".length())
                                .replace(File.separatorChar, '.');
                        classes.add(Class.forName(name, false, loader));
                    }
                }
            }
        } catch (IOException | URISyntaxException | ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
        return classes;
    }

    private static void collect(Type type, Set<Class<?>> out) {
        switch (type) {
            case null -> {
            }
            case Class<?> plain when plain.isArray() -> collect(plain.getComponentType(), out);
            case Class<?> plain when !plain.isPrimitive() -> out.add(plain);
            case ParameterizedType parameterized -> {
                collect(parameterized.getRawType(), out);
                for (Type argument : parameterized.getActualTypeArguments()) {
                    collect(argument, out);
                }
            }
            case WildcardType wildcard -> {
                for (Type bound : wildcard.getUpperBounds()) {
                    collect(bound, out);
                }
            }
            case GenericArrayType array -> collect(array.getGenericComponentType(), out);
            default -> {
            }
        }
    }
}
