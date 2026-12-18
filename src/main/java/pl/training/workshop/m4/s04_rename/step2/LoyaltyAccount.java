package pl.training.workshop.m4.s04_rename.step2;

/** Konto lojalnościowe klienta. Eksportowane do CRM przez {@code JsonExport}: nazwy pól to klucze JSON. */
class LoyaltyAccount {
    String cstNm;
    int points;

    LoyaltyAccount(String cstNm) {
        this.cstNm = cstNm;
    }
}
