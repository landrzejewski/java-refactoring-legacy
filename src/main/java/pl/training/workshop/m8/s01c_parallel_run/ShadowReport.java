package pl.training.workshop.m8.s01c_parallel_run;

/** Raport weryfikacji w cieniu. Zbiera też zgodności, żeby było widać, które przypadki przeszły weryfikację. */
public interface ShadowReport {
    void record(ShadowEvent event);
}
