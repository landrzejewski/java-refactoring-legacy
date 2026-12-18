package pl.training.workshop.m6.s06_decorator.step2;

import pl.training.workshop.m6.s06_decorator.LineRequest;

/**
 * Jedno miejsce składania dekoratorów (slajd 6.6, mechanika, punkt 5). Kolejność warstw należy do zachowania,
 * więc zapisujemy ją tutaj i obejmujemy testem.
 */
class ItemAssembler {
    Item assemble(LineRequest request) {
        Item item = new LineItem(request.product(), request.giftWrap(), request.insured());
        if (request.express()) {
            item = new Express(item);
        }
        return item;
    }
}
