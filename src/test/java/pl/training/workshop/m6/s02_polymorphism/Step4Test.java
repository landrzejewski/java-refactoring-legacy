package pl.training.workshop.m6.s02_polymorphism;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

@DisplayName("m6/s02 step4")
final class Step4Test extends MembershipContractTest {
    @Override
    protected MembershipCatalog newCatalog() {
        return new pl.training.workshop.m6.s02_polymorphism.step4.MembershipModule();
    }

    /** Jeden {@code switch} tworzący jest dozwolony (R. Martin), ale tylko tam, gdzie obiekty powstają. */
    @Test
    @DisplayName("o rodzaj członkostwa pyta już tylko mapper, który tworzy obiekty")
    void onlyTheMapperKnowsMembershipTypes() {
        List<String> files = Sources.javaFiles("pl.training.workshop.m6.s02_polymorphism.step4").stream()
                .filter(file -> Sources.read(file).contains("MembershipType"))
                .map(Path::getFileName)
                .map(Path::toString)
                .toList();
        assertEquals(List.of("MembershipMapper.java"), files);
    }
}
