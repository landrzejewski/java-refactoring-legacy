package pl.training.workshop.m6.s06_decorator.start;

import java.util.List;

/** Stacja pakowania w magazynie: wybiera pozycje do zapakowania na prezent. */
public class PackingStation {
    public List<String> toWrap(List<LineItem> items) {
        return items.stream().filter(LineItem::isGiftWrap).map(LineItem::sku).toList();
    }
}
