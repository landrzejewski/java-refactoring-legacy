package pl.training.workshop.m6.s15b_visitor_sealed.step2;

import java.math.BigDecimal;

record Food(String name, BigDecimal net) implements Item {
    @Override
    public <R> R accept(ItemVisitor<R> visitor) {
        return visitor.visitFood(this);
    }
}
