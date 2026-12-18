# Moduł 5, scena s10. Ukrywanie pól i metod static

**Technika:** usunięcie ukrywania (Encapsulate Field, przekazanie stanu przez konstruktor, metoda instancji zamiast `static`) · **Slajd:** 5. Wiązanie dynamiczne i statyczne; 5.1. Przesłanianie pól i pola statyczne
**Kod:** `start/Ticket.java`, `start/StudentTicket.java` · **Test:** `scripts/warsztat.sh test m5/s10` (albo ⌃R w IntelliJ na `S10SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s10”

## Teoria

Pola i metody `static` nie są polimorficzne. Wiąże je kompilator, według typu, w którym stoi odwołanie, a nie maszyna wirtualna według klasy obiektu. Pole albo metoda statyczna o tej samej nazwie w podklasie nie nadpisuje elementu bazy, tylko go ukrywa (przesłania).

Ukryte pole to dwa niezależne pola w jednym obiekcie. Metody bazy czytają jedno, metody podklasy drugie, a który zobaczy klient, zależy od typu jego zmiennej. Kompilator nie zgłasza błędu. Taki stan powstaje często po Pull Up Field, gdy w podklasie zostanie stara deklaracja.

Reguła: stan przekazujemy do bazy przez konstruktor (`super(...)`), a nie redeklarujemy. Zachowanie, które ma zależeć od obiektu, musi być metodą instancji. `@Override` na metodzie statycznej daje błąd kompilacji, więc adnotacja chroni przed pomyłką.

## Sytuacja

`StudentTicket` deklaruje pole `type` i statyczne `category()` o tych samych nazwach co `Ticket`. Wygląda to na nadpisanie, ale jest ukryciem:

```java
StudentTicket student = new StudentTicket();
Ticket sameObject = student;
student.type      // "STUDENT"
sameObject.type   // "NORMAL" - drugie pole w tym samym obiekcie
```

`label()` jest skompilowane w `Ticket`, więc czyta `Ticket.type` i woła `Ticket.category()`. Dla studenta zwraca `"BILET: NORMAL"`.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s10 0 1` (0 = start).

1. **Jedno pole zamiast dwóch (`step1`).** W `Ticket` pole `type` staje się `private final`, ustawiane przez `protected Ticket(String type)`, z akcesorem `type()`. Publiczny konstruktor bez parametrów przekazuje `"NORMAL"`. `StudentTicket` usuwa swoje pole i woła `super("STUDENT")`.
   **Dlaczego:** w obiekcie zostaje jedno pole. Etykieta studenta to już `"BILET: STUDENT"`, ale kategoria jest jeszcze statyczna.
2. **`category()` jako metoda instancji (`step2`).** W obu klasach znika `static`, a `StudentTicket` dostaje `@Override`.
   **Dlaczego:** wywołanie `category()` w `label()` wybiera teraz wersję według klasy obiektu. Wynik: `"BILET ULGOWY: STUDENT"`, bez względu na typ referencji.

## Na co uważać

- Zachowanie świadomie się zmienia: etykieta studenta jest wreszcie poprawna.
- Krok 1 usuwa publiczne pole z API. Klienci, którzy czytali `ticket.type`, muszą przejść na `ticket.type()`.
- Pull Up Field bez usunięcia deklaracji w podklasie tworzy ukrycie zamiast przeniesienia.
- `static synchronized` blokuje obiekt `Class` typu, w którym metoda jest zadeklarowana. Pull Up takiej metody sprawia, że dwie podklasy zaczynają dzielić jedną blokadę.
- Wywołanie metody statycznej przez instancję (`ticket.category()` przy `static`) kompiluje się z ostrzeżeniem i myli czytelnika.

## Testy

- `S10EquivalenceTest` - bilet normalny ma tę samą etykietę `"BILET: NORMAL"` w każdym wariancie.
- `S10SolutionTest` - testy `start...` czytają oba pola refleksją (żeby moduł kompilował się także po naprawie start) i dokumentują pułapkę; zrobią się czerwone, gdy naprawisz start na żywo. Pozostałe pokazują stan po kroku 1 (`"BILET: STUDENT"`, brak drugiego pola) i rozwiązanie (`"BILET ULGOWY: STUDENT"` przez typ bazowy).

## Efekt

Jedno prywatne pole i jedna polimorficzna metoda. `label()` daje ten sam wynik dla `Ticket t = new StudentTicket()` i dla `StudentTicket s`.
