package pl.training.workshop.m8.s01c_parallel_run.step1;

import java.util.List;

import pl.training.workshop.m8.s01c_parallel_run.Effect;
import pl.training.workshop.m8.s01c_parallel_run.Mailer;
import pl.training.workshop.m8.s01c_parallel_run.QuoteStore;

/** Imperatywna powłoka: wykonuje zaplanowane skutki po kolei. Nie podejmuje żadnych decyzji. */
final class EffectExecutor {
    private final QuoteStore store;
    private final Mailer mailer;

    EffectExecutor(QuoteStore store, Mailer mailer) {
        this.store = store;
        this.mailer = mailer;
    }

    void execute(List<Effect> effects) {
        for (Effect effect : effects) {
            switch (effect) {
                case Effect.SaveQuote save -> store.save(save.quoteId(), save.total());
                case Effect.SendEmail mail -> mailer.send(mail.to(), mail.subject(), mail.body());
            }
        }
    }
}
