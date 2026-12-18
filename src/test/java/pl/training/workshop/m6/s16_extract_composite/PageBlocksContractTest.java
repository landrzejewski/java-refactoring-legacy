package pl.training.workshop.m6.s16_extract_composite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie bloków strony produktu zapisane PRZED wyodrębnieniem Kompozytu. Najważniejsze są różnice
 * w zarządzaniu kolekcją między sekcją a listą cech (slajd „Podobieństwo kodu a wspólna reguła”):
 * żywa lista vs kopia oraz odrzucany vs pomijany {@code null}. Trzeba je przypiąć testami, zanim
 * cokolwiek trafi do wspólnej nadklasy.
 */
abstract class PageBlocksContractTest {
    // Hooki wariantu: tworzenie bloków i wywołania metod, których nazwy różnią się między klasami.
    protected abstract Block paragraph(String text);

    protected abstract Block section(String title);

    protected abstract void addToSection(Block section, Block child);

    protected abstract List<Block> sectionChildren(Block section);

    protected abstract Block featureList();

    protected abstract void addToFeatureList(Block list, Block item);

    protected abstract List<Block> featureItems(Block list);

    protected abstract void appendDisclaimer(Block section);

    /** Hook: od kroku 4 getter sekcji zwraca kopię (świadoma zmiana zachowania, osobny test). */
    protected boolean sectionChildrenIsCopy() {
        return false;
    }

    private Block sectionWith(String title, Block... children) {
        Block section = section(title);
        for (Block child : children) {
            addToSection(section, child);
        }
        return section;
    }

    private Block featuresWith(String... texts) {
        Block list = featureList();
        for (String text : texts) {
            addToFeatureList(list, paragraph(text));
        }
        return list;
    }

    @Nested
    @DisplayName("tekst bloków")
    class Text {
        @Test
        @DisplayName("sekcja: tytuł, potem elementy rozdzielone nowymi liniami")
        void sectionJoinsWithNewLines() {
            Block section = sectionWith("Opis", paragraph("Smukły telefon."), paragraph("Ekran 6,1 cala."));
            assertEquals("Opis\nSmukły telefon.\nEkran 6,1 cala.", section.text());
        }

        /** Łapie: „sprzątanie” końcowej nowej linii przy przenoszeniu wspólnego kodu do nadklasy. */
        @Test
        @DisplayName("pusta sekcja kończy się nową linią (zachowanie zastane)")
        void emptySectionEndsWithNewLine() {
            assertEquals("Opis\n", section("Opis").text());
        }

        /**
         * Łapie: wspólna metoda {@code text()} w nadklasie z parametrem przywracającym różnicę.
         * Sekcja i lista mają dwie różne reguły tekstu, choć pętle wyglądają podobnie.
         */
        @Test
        @DisplayName("lista cech: każdy element z „- ”")
        void featureListPrefixesItems() {
            assertEquals("- Wodoodporny\n- 2 lata gwarancji", featuresWith("Wodoodporny", "2 lata gwarancji").text());
        }

        @Test
        @DisplayName("pusta lista cech daje pusty tekst")
        void emptyFeatureList() {
            assertEquals("", featureList().text());
        }

        @Test
        @DisplayName("lista cech w sekcji: oba bloki są wymienne jako Block (LSP)")
        void featureListInsideSection() {
            Block section = sectionWith("Cechy", paragraph("Najważniejsze:"), featuresWith("Wodoodporny", "NFC"));
            assertEquals("Cechy\nNajważniejsze:\n- Wodoodporny\n- NFC", section.text());
        }
    }

    @Nested
    @DisplayName("redakcja")
    class Editing {
        /**
         * Łapie: zmianę gettera sekcji na kopię (krok 4) PRZED przełączeniem {@code PageEditor} na {@code add}
         * (krok 1). Z {@code List.copyOf} dopisanie kończy się wyjątkiem, z {@code new ArrayList<>(...)}
         * zastrzeżenie po cichu znika ze strony.
         */
        @Test
        @DisplayName("zastrzeżenie pojawia się na końcu sekcji")
        void disclaimerIsAppended() {
            Block section = sectionWith("Zdjęcia", paragraph("Galeria"));
            appendDisclaimer(section);
            assertEquals("Zdjęcia\nGaleria\nZdjęcia mają charakter poglądowy.", section.text());
        }
    }

    @Nested
    @DisplayName("zarządzanie elementami podrzędnymi")
    class Management {
        @Test
        @DisplayName("sekcja odrzuca null z komunikatem „child”")
        void sectionRejectsNull() {
            Block section = section("Opis");
            var error = assertThrows(NullPointerException.class, () -> addToSection(section, null));
            assertEquals("child", error.getMessage());
        }

        /** Łapie: przeniesienie {@code add} z sekcji do nadklasy bez nadpisania w liście cech. */
        @Test
        @DisplayName("lista cech po cichu pomija null")
        void featureListSkipsNull() {
            Block list = featuresWith("NFC");
            addToFeatureList(list, null);
            assertEquals(1, featureItems(list).size());
            assertEquals("- NFC", list.text());
        }

        @Test
        @DisplayName("lista cech zwraca kopię: późniejsze dodanie jej nie zmienia, a zmiana kopii jest niemożliwa")
        void featureItemsAreSnapshot() {
            Block list = featuresWith("NFC");
            List<Block> snapshot = featureItems(list);
            addToFeatureList(list, paragraph("5G"));
            assertEquals(1, snapshot.size());
            assertThrows(UnsupportedOperationException.class, () -> snapshot.add(paragraph("x")));
        }

        /**
         * Start-krok 3: żywa lista. Krok 4: kopia - to już nie refaktoryzacja, tylko świadoma zmiana
         * zachowania (osobny commit), bezpieczna po kroku 1. Hook {@link #sectionChildrenIsCopy()}.
         */
        @Test
        @DisplayName("getter sekcji: żywa lista do kroku 3, kopia od kroku 4")
        void sectionChildrenLiveOrCopy() {
            Block section = sectionWith("Opis", paragraph("A"));
            List<Block> children = sectionChildren(section);
            addToSection(section, paragraph("B"));
            if (sectionChildrenIsCopy()) {
                assertEquals(1, children.size());
                assertThrows(UnsupportedOperationException.class, () -> children.add(paragraph("C")));
            } else {
                assertEquals(2, children.size());
            }
        }
    }
}
