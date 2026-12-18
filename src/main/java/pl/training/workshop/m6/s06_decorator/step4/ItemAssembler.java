package pl.training.workshop.m6.s06_decorator.step4;

import pl.training.workshop.m6.s06_decorator.LineRequest;

/**
 * Jedno miejsce składania dekoratorów (slajd 6.6, mechanika, punkt 5). Kolejność warstw należy do zachowania,
 * więc zapisujemy ją tutaj i obejmujemy testem: ubezpieczenie liczy procent od ceny z pakowaniem.
 */
class ItemAssembler {
    Item assemble(LineRequest request) {
        Item item = new LineItem(request.product());
        if (request.giftWrap()) {
            item = new GiftWrapped(item);          // kolejność jak w starym kodzie
        }
        if (request.insured()) {
            item = new Insured(item);
        }
        if (request.express()) {
            item = new Express(item);
        }
        return item;
    }
}
