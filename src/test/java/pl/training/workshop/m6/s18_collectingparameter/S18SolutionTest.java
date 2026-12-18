package pl.training.workshop.m6.s18_collectingparameter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import pl.training.workshop.m6.s18_collectingparameter.step3.Warnings;

/** Parametr zbierający ma wąskie API (tylko dopisanie i podsumowanie), a format wyniku jest w jednym miejscu. */
final class S18SolutionTest {
    @Test
    void collectingParameterOnlyAllowsAppending() {
        Set<String> publicMethods = Arrays.stream(Warnings.class.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()) && !method.isSynthetic())
                .map(Method::getName)
                .collect(Collectors.toSet());
        assertEquals(Set.of("add", "summary"), publicMethods, "żadnego clear, remove ani dostępu do listy");
    }

    @Test
    void formatOfTheResultLivesInWarnings() {
        Warnings warnings = new Warnings();
        assertEquals("OK", warnings.summary());
        warnings.add("brak e-maila");
        warnings.add("brak miejsc");
        assertEquals("brak e-maila; brak miejsc", warnings.summary());
    }
}
