# m1/s06 – Koszt dostawy po pięciu łatkach: skutki starzenia i mechanizm, który je wytworzył

**Slajdy:** 1.6 (Prawa ewolucji oprogramowania (Lehman) · Starzenie się oprogramowania (Parnas) · Przyczyny organizacyjne i techniczne · Entropia oprogramowania i analiza mechanizmu)
**Technika:** test charakteryzujący każdej łatki, Move Function (Fowler) do właściciela reguły, scalenie skopiowanej reguły we wspólną funkcję z własnym testem
**Kod:** `start/ShippingCostCalculator.java` · kontrakt (nie zmieniaj): `ShippingCosts`, konstruktor `ShippingCostCalculator()`
**Test:** `scripts/warsztat.sh test m1/s06` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

- **Lehman.**
  - Prawo ciągłej zmiany: program typu E musi być stale dostosowywany, inaczej traci przydatność.
  - Prawo rosnącej złożoności: każda zmiana dodaje złożoność, chyba że wykonuje się pracę celowo ukierunkowaną na jej zmniejszenie.

  Kod pogarsza się więc także w kompetentnych zespołach.
- **Parnas.** Dwie przyczyny starzenia:
  - brak dostosowania (lack of movement);
  - chirurgia bez znajomości projektu (ignorant surgery): każda zmiana z osobna działa, ale razem zacierają strukturę.

  Lekarstwo to zapisane założenia i przeglądy przez osoby, które je znają.
- **Przyczyny organizacyjne i techniczne:** zmienione założenia, nagradzanie tylko nowych funkcji, komponent bez właściciela, odchodząca wiedza. Najważniejsza w tej scenie: **brak szybkich testów sprawia, że skopiowanie reguły jest dla programisty racjonalne.** Zmiana kopii ogranicza ryzyko do jednego miejsca.
- **Entropia (Hunt, Thomas):** teoria wybitych szyb. Widoczne obejścia zachęcają do kolejnych.
- **Analiza mechanizmu, nie osób.** „Ktoś skopiował kod” kończy analizę za wcześnie. Refaktoryzacja usuwa skutki. Jeśli mechanizm działa dalej, problem wróci gdzie indziej.

## Sytuacja

Oś czasu `ShippingCostCalculator` (z historii repozytorium i zgłoszeń):

| Rok | Zespół | Łatka | Dlaczego tak (mechanizm) |
| --- | --- | --- | --- |
| 2018 | sklep | 14,99 zł, darmowa od 200 zł | projekt pierwotny: jedna reguła, jeden właściciel |
| 2019 | B2B | `if (customerId.startsWith("B2B")) return 9.99` | termin podpisania umowy z hurtowniami; zespół B2B nie miał „swojego” miejsca na cennik klienta, więc dopisał regułę tam, gdzie liczono dostawę |
| 2020 | marketing | dopłata świąteczna 1–24 grudnia, `getMonthValue() == 12 && day <= 24` | piątek wieczór przed kampanią; moduł bez właściciela, nikt nie przeglądał zmiany |
| 2020 | koszyk | ta sama dopłata skopiowana do `estimate()`, zapisana jako `DECEMBER && day < 25` | `cost()` nie miało testów; użycie go w koszyku groziło regresją w kasie, a kopia ograniczała ryzyko do koszyka |
| 2021 | aplikacja | parametr `fromMobileApp` i próg 150 zł | zespół aplikacji nie znał `estimate()`; podgląd w koszyku aplikacji od tej pory pokazuje zły koszt |
| 2022 | obsługa klienta | `if (zip.startsWith("72-6")) +20` (prom do Świnoujścia) | reklamacja klienta; poprawka „na szybko” bez nazwy reguły |

Każda łatka z osobna była rozsądna. Razem dały:

- regułę klienta w kalkulatorze dostawy;
- dwie różnie zapisane kopie dopłaty świątecznej;
- rozjazd szacunku z kasą w aplikacji;
- komentarze `// hurt`, `// SWIETA`, `// prom` zamiast założeń.

## Kroki

0. **Przeczytaj oś czasu, a potem `ShippingPatchesContractTest`.** Jest tam grupa testów na każdą łatkę i test rozjazdu (`estimateIgnoresMobileThreshold`).
1. **Testy charakteryzujące każdej łatki i zapisane założenia (`step1`).** Każdy blok łatki dostaje komentarz: rok, zespół, założenie i nazwę testu. Logika bez zmian.
   **Dlaczego:** Parnas zalecał zapisywanie założeń projektu. Następca nie będzie ich odtwarzał z kodu, często błędnie. Testy są jednocześnie warunkiem kolejnych kroków.
2. **Move Function: reguła B2B do właściciela (`step2`).** `CustomerPricingPolicy.flatShipping(customerId)` zwraca `Optional<BigDecimal>`. Kalkulator pyta o ryczałt na początku `cost()`, jak w start.
   **Dlaczego:** reguła zmienia się razem z umowami B2B, a nie z cennikiem przewoźnika. Ma teraz właściciela i miejsce, w którym następna umowa nie trafi do kalkulatora dostawy.
3. **Scalenie skopiowanej reguły (`step3`).** `HolidaySurcharge.appliesOn(date)` i `addTo(cost, date)` są używane w `cost()` i `estimate()`. Reguła ma własne testy (`Step3Test.HolidaySurchargeRule`).
   **Dlaczego:** samo scalenie usuwa skutek. Własny test wspólnej reguły zmienia mechanizm: następny zespół może jej użyć bez strachu, więc nie musi jej kopiować. Test `holidayDateLivesInOnePlace` pilnuje, żeby nowa kopia nie powstała.

## Na co uważać

- **Kolejność reguł przy przenoszeniu B2B.** Ryczałt omija dopłatę świąteczną i promową. Jeśli po przeniesieniu ryczałt tylko podstawia koszt bazowy (`cost = flat`), a dopłaty doliczają się dalej, wynik to 34,99 zamiast 9,99. Łapie to `b2bIgnoresHolidayAndFerry`.
- **„Ulepszenie” przy przenoszeniu.** `equalsIgnoreCase` albo `toUpperCase` zmienia zachowanie dla `b2b-7`. Łapie to `b2bPrefixIsCaseSensitive`.
- **Granica przy scalaniu kopii.** Kopie zapisano jako `<= 24` i `< 25`. Scalenie z `isBefore(24 grudnia)` albo `< 24` gubi Wigilię. Łapie to `holidaySurchargeFromDecember1To24`.
- **Naprawa rozjazdu „przy okazji”.** Dodanie progu 150 do `estimate()` to zmiana zachowania (inny podgląd w koszyku). Łapie ją `estimateIgnoresMobileThreshold`. To osobna decyzja zespołu koszyka i osobny commit.
- **Szukanie winnego.** Zdanie „marketing wkleił kod w piątek” niczego nie naprawia. Mechanizmy to: brak właściciela modułu, brak testów `cost()` i brak przeglądu zmian. Bez ich zmiany szósta łatka trafi w nowe przypadkowe miejsce.

## Testy

- `ShippingPatchesContractTest`: 10 testów w grupach „reguła pierwotna” i „łatki 1–5”. Przechodzi na każdym wariancie.
- `Step3Test` ma dodatkowo grupę `HolidaySurchargeRule`: dwa testy reguły wywoływanej bezpośrednio i test źródeł (data świąteczna tylko w `HolidaySurcharge.java`). Wspólna reguła istnieje dopiero od kroku 3.

## Efekt

Reguła B2B ma właściciela, dopłata świąteczna ma jedno miejsce i własne testy, a każda łatka ma zapisane założenie. Zostały dwie decyzje dla właścicieli: rozjazd szacunku w aplikacji i parametr-flaga `fromMobileApp` (kandydat na osobny kanał sprzedaży, część 7). Obie są nazwane i utrwalone testami.

## Pytanie kontrolne

Dlaczego refaktoryzacja nie wystarcza, jeśli mechanizm, który wytworzył kopię reguły, działa dalej? Co w tej scenie zmieniło mechanizm, a co tylko usunęło skutek?
