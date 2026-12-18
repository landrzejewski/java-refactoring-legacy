package pl.training.workshop.m6.s06_decorator.step1;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m6.s06_decorator.CartLines;
import pl.training.workshop.m6.s06_decorator.LineRequest;

/** Koszyk. Punkt wejścia testów - nie zmieniaj sygnatury konstruktora. */
public class Cart implements CartLines {
    private final List<LineItem> items = new ArrayList<>();
    private final PackingStation packing = new PackingStation();

    public Cart() {
    }

    @Override
    public void add(LineRequest request) {
        items.add(new LineItem(request.product(), request.giftWrap(), request.insured(), request.express()));
    }

    @Override
    public List<BigDecimal> prices() {
        return items.stream().map(LineItem::price).toList();
    }

    @Override
    public List<String> descriptions() {
        return items.stream().map(LineItem::description).toList();
    }

    @Override
    public List<String> toWrap() {
        return packing.toWrap(items);
    }
}
