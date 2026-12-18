package pl.training.workshop.m1.s01_legacy_definition.step3;

import java.util.List;

/**
 * Krok 3: wynik diagnozy {@code OrderTotals} i {@code OrderConfirmationMail} zapisany jako dane, a nie jako
 * ocena „ten kod jest zły”. Każde ustalenie ma rodzaj, więc wiadomo, jakie postępowanie mu się należy.
 */
public final class OrderTotalsFindings {

    private OrderTotalsFindings() {
    }

    public static List<Finding> all() {
        return List.of(
                new Finding(FindingKind.DEFECT,
                        "VAT jest liczony tylko od towarów, bez kosztu dostawy 14,99 zł",
                        "regulamin §4: VAT od towarów po rabatach i od dostawy; dotyczy każdego zamówienia poniżej 200 zł",
                        "VAT na małych zamówieniach jest zaniżony o ok. 3,45 zł (23% z 14,99 zł)",
                        "test defect_shippingNotTaxed: 41.17 zamiast 44.61 dla koszyka za 178,98 zł"),
                new Finding(FindingKind.SMELL,
                        "reguła rabatu stałego klienta jest zapisana dwa razy: w OrderTotals i OrderConfirmationMail",
                        "marketing planuje w kolejnym kwartale nowe progi rabatu (10 i 20 zamówień)",
                        "każda zmiana progu wymaga dwóch zgodnych poprawek; rozjazd to mail obiecujący inny rabat niż na rachunku",
                        "test loyaltyCopiesAgreeAtBoundary - dziś kopie są zgodne, ale zapisane inaczej (>= 10 i > 9)"),
                new Finding(FindingKind.CONSTRAINT,
                        "stawka 23% i obowiązek doliczenia dostawy do podstawy VAT wynikają z ustawy o VAT",
                        "zespół nie decyduje o stawce ani o podstawie opodatkowania",
                        "regułę można tylko odizolować (np. stawka w jednym miejscu), nie da się jej negocjować",
                        "ustawa o VAT, art. 29a ust. 6 - koszty transportu wchodzą do podstawy opodatkowania"),
                new Finding(FindingKind.RISK,
                        "próg darmowej dostawy jest sprawdzany po rabacie stałego klienta - regulamin tego nie opisuje",
                        "reguła jest znana tylko z kodu (ryzyko funkcjonalne, slajd 1.2)",
                        "stały klient z koszykiem za 210 zł płaci za dostawę, a klient bez rabatu - nie; możliwe reklamacje",
                        "test shippingThresholdAfterLoyaltyDiscount"));
    }
}
