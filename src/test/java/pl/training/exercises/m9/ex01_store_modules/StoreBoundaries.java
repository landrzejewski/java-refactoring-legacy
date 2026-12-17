package pl.training.exercises.m9.ex01_store_modules;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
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
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Kontrola granic modułów. Każdy bezpośredni podpakiet {@link #modulesRoot()} traktujemy jako moduł.
 * Sprawdzamy skompilowane klasy przez refleksję, więc test nie zależy od katalogu, z którego go uruchomiono.
 */
abstract class StoreBoundaries {

    private static final Set<String> TECHNICAL_NAMES =
            Set.of("controller", "controllers", "service", "services", "repository", "repositories", "model", "dto", "util");

    /** Pakiet, w którym leżą moduły, np. "...ex01_store_modules.solution". */
    protected abstract String modulesRoot();

    @Test
    void modulesAreNamedAfterBusinessAreas() {
        Set<String> technical = new HashSet<>(modules().keySet());
        technical.retainAll(TECHNICAL_NAMES);

        assertTrue(technical.isEmpty(), "pakiety nazwane według techniki, a nie biznesu: " + technical);
    }

    @Test
    void eachModuleExposesOneFacadeAndRecords() {
        List<String> problems = new ArrayList<>();
        modules().forEach((module, classes) -> {
            List<String> publicClasses = classes.stream()
                    .filter(type -> type.getEnclosingClass() == null)
                    .filter(type -> Modifier.isPublic(type.getModifiers()))
                    .filter(type -> !type.isRecord())
                    .map(Class::getSimpleName)
                    .sorted()
                    .toList();
            if (publicClasses.size() > 1) {
                problems.add(module + " " + publicClasses);
            }
        });

        assertTrue(problems.isEmpty(), "moduł powinien mieć jedną publiczną klasę (API), a ma więcej: " + problems);
    }

    @Test
    void moduleApiUsesOnlyPublicTypes() {
        List<String> problems = new ArrayList<>();
        modules().values().stream().flatMap(List::stream)
                .filter(type -> Modifier.isPublic(type.getModifiers()))
                .forEach(type -> {
                    for (Method method : type.getDeclaredMethods()) {
                        if (Modifier.isPublic(method.getModifiers())) {
                            Set<Class<?>> used = new HashSet<>();
                            collect(method.getGenericReturnType(), used);
                            for (Type parameter : method.getGenericParameterTypes()) {
                                collect(parameter, used);
                            }
                            used.stream().filter(usedType -> !Modifier.isPublic(usedType.getModifiers()))
                                    .forEach(usedType -> problems.add(type.getSimpleName() + "." + method.getName()
                                            + " -> " + usedType.getSimpleName()));
                        }
                    }
                    for (Constructor<?> constructor : type.getConstructors()) {
                        Set<Class<?>> used = new HashSet<>();
                        for (Type parameter : constructor.getGenericParameterTypes()) {
                            collect(parameter, used);
                        }
                        used.stream().filter(usedType -> !Modifier.isPublic(usedType.getModifiers()))
                                .forEach(usedType -> problems.add(type.getSimpleName() + "(...) -> " + usedType.getSimpleName()));
                    }
                });

        assertTrue(problems.isEmpty(), "API modułu wystawia typy wewnętrzne: " + problems);
    }

    /** Moduł (nazwa podpakietu) -> jego klasy, łącznie z klasami w głębszych podpakietach. */
    private Map<String, List<Class<?>>> modules() {
        Map<String, List<Class<?>>> modules = new TreeMap<>();
        for (Class<?> type : classesUnder(modulesRoot())) {
            String relative = type.getPackageName().substring(modulesRoot().length());
            if (relative.isEmpty()) {
                continue;
            }
            String module = relative.substring(1).split("\\.")[0];
            modules.computeIfAbsent(module, name -> new ArrayList<>()).add(type);
        }
        assertFalse(modules.size() < 2, "w " + modulesRoot() + " nie znaleziono modułów (podpakietów)");
        return modules;
    }

    private static List<Class<?>> classesUnder(String rootPackage) {
        ClassLoader loader = StoreBoundaries.class.getClassLoader();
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
