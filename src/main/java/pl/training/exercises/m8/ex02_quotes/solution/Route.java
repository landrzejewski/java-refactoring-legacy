package pl.training.exercises.m8.ex02_quotes.solution;

/** Kto odpowiada za dany typ przesyłki. Kolejność wartości to kolejność przejmowania typu. */
public enum Route {
    /** Odpowiada stary system; nowa wycena nie jest liczona. */
    LEGACY,
    /** Odpowiada stary system, nowa wycena liczy się w cieniu, a różnice trafiają do raportu. */
    SHADOW,
    /** Odpowiada nowa wycena; stary system nie jest już wołany. */
    MODERN
}
