package pl.training.workshop.m6.s06_decorator.step3;

import java.util.List;

/** Stacja pakowania w magazynie: wybiera pozycje do zapakowania na prezent. */
public class PackingStation {
    public List<String> toWrap(List<Item> items) {
        return items.stream().filter(Item::requiresWrapping).map(Item::sku).toList();
    }
}
