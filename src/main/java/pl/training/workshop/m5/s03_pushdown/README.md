# Moduł 5, scena s03. Push Down Method/Field i asymetria przesunięć

**Technika:** Push Down Method, Push Down Field · **Slajd:** 5.2
**Kod:** `start/Ticket.java`, `start/StudentTicket.java`, `start/BoxOffice.java` · **Test:** `scripts/warsztat.sh test m5/s03` (albo ⌃R w IntelliJ na `S03EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s03”

## Teoria

Push Down przenosi metodę lub pole z klasy bazowej do tych podklas, które naprawdę ich potrzebują. Zawęża kontrakt bazy, który obiecuje za dużo. Typowe sygnały: override rzucający `UnsupportedOperationException`, pole puste w części obiektów, wywołania metody bazy tylko po sprawdzeniu `instanceof`.

Kolejność ma znaczenie. Najpierw klienci przestają wołać metodę przez typ bazowy. Potem zachowanie, które korzysta z pola, przenosimy tam, gdzie pole ma trafić. Na końcu samo pole. W odwrotnej kolejności kod bazy przestanie się kompilować albo powstaną dwa niezależne pola: w bazie i w podklasie.

Pull Up i Push Down nie są symetryczne dla skompilowanych klientów. Maszyna wirtualna szuka metody w klasie i jej nadklasach, nigdy w podklasach. Po Pull Up stary klient znajdzie metodę wyżej, po Push Down stary klient wołający metodę na typie bazowym dostanie `NoSuchMethodError`.

## Sytuacja

`Ticket` ma `upgradeToVip()`, `isVipUpgraded()` i pole `vipUpgraded`, a `price()` dolicza 10.00, gdy bilet podniesiono do VIP. Sens ma to tylko dla biletu normalnego. Bilet studencki odmawia:

```java
@Override
public void upgradeToVip() {
    throw new UnsupportedOperationException("bilet ulgowy nie ma dopłaty VIP");
}
```

`BoxOffice` pracuje na typie bazowym i przed wywołaniem sprawdza `ticket instanceof StandardTicket`. Każdy nowy bilet bez VIP będzie musiał robić to samo, a klient, który zapomni o `instanceof`, dostanie wyjątek.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s03 0 1` (0 = start).

1. **Klienci na podtyp (`step1`).** `BoxOffice.sell(...)` od razu zwraca cenę biletu studenckiego, a dla normalnego używa zmiennej typu `StandardTicket`. `instanceof` znika.
   **Dlaczego:** zanim przesuniemy metodę w dół, nikt nie może jej wołać przez typ bazowy. Find Usages na `Ticket.upgradeToVip` pokazuje już tylko wywołania na `StandardTicket`.
2. **Najpierw zachowanie: hak `surcharge()` (`step2`).** `Ticket.price()` dolicza `surcharge()`, które w bazie zwraca zero. `StandardTicket` nadpisuje `surcharge()` i zwraca 10.00 po podniesieniu do VIP.
   **Dlaczego:** baza przestaje czytać pole `vipUpgraded`, więc można je przenieść. Ceny się nie zmieniają.
3. **Push Members Down (`step3`).** Pole `vipUpgraded` i metody `upgradeToVip()`, `isVipUpgraded()` przechodzą do `StandardTicket`. Override rzucający wyjątek w `StudentTicket` znika.
   **Dlaczego:** baza obiecuje tylko to, co prawdziwe dla wszystkich biletów: cenę i punkty rozszerzenia `surcharge()` oraz `discountPercent()`.

## Na co uważać

- W opublikowanej bibliotece Push Down to zmiana łamiąca. Stary `.class` klienta ma w sobie wywołanie `Ticket.upgradeToVip` i dostanie `NoSuchMethodError`.
- Jeśli metody potrzebuje kilka podklas, przesuwamy ją do najbliższego wspólnego przodka, a nie kopiujemy do każdej z nich.
- Zostawienie pola w bazie i skopiowanie go do podklasy daje dwa niezależne pola o tej samej nazwie.
- Student, który prosi o VIP, płaci w każdym kroku tyle samo co bez VIP. Ta prośba była ignorowana także w start i tak zostaje.

## Testy

- `S03EquivalenceTest` - ceny biletu normalnego (z dopłatą VIP i bez) i studenckiego (także z prośbą o VIP) są identyczne w start i każdym kroku.
- `S03SolutionTest` - przed Push Down bilet studencki rzuca `UnsupportedOperationException`, a `getMethod("upgradeToVip")` na `StandardTicket` znajduje metodę zadeklarowaną w `Ticket` (tak działa linkowanie po Pull Up); po Push Down `Ticket` nie ma ani metody, ani pola.

## Efekt

Stan i operacja VIP mieszkają w `StandardTicket`. `StudentTicket` niczego nie odmawia, a klient nie sprawdza typów. Kontrakt bazy jest węższy, ale uczciwy.
