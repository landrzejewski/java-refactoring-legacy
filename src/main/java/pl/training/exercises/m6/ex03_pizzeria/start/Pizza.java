package pl.training.exercises.m6.ex03_pizzeria.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Pizza {

    private final String name;
    private final String size;
    private final BigDecimal basePrice;
    private final boolean doubleCheese;
    private final boolean jalapeno;
    private final boolean glutenFree;
    private final boolean stuffedCrust;
    private final boolean lunch;

    public Pizza(String name, String size, BigDecimal basePrice) {
        this(name, size, basePrice, false, false, false, false, false);
    }

    public Pizza(String name, String size, BigDecimal basePrice, boolean doubleCheese) {
        this(name, size, basePrice, doubleCheese, false, false, false, false);
    }

    public Pizza(String name, String size, BigDecimal basePrice, boolean doubleCheese, boolean jalapeno) {
        this(name, size, basePrice, doubleCheese, jalapeno, false, false, false);
    }

    public Pizza(String name, String size, BigDecimal basePrice, boolean doubleCheese, boolean jalapeno,
                 boolean glutenFree, boolean stuffedCrust, boolean lunch) {
        if (!size.equals("S") && !size.equals("M") && !size.equals("L")) {
            throw new IllegalArgumentException("Nieznany rozmiar: " + size);
        }
        if (stuffedCrust && !size.equals("L")) {
            throw new IllegalArgumentException("Brzeg z serem tylko dla rozmiaru L");
        }
        this.name = name;
        this.size = size;
        this.basePrice = basePrice;
        this.doubleCheese = doubleCheese;
        this.jalapeno = jalapeno;
        this.glutenFree = glutenFree;
        this.stuffedCrust = stuffedCrust;
        this.lunch = lunch;
    }

    public BigDecimal price() {
        BigDecimal p = basePrice;
        if (size.equals("S")) {
            p = p.subtract(new BigDecimal("5.00"));
        } else if (size.equals("L")) {
            p = p.add(new BigDecimal("8.00"));
        }
        if (glutenFree) {
            p = p.add(p.multiply(new BigDecimal("0.15")).setScale(2, RoundingMode.HALF_UP));
        }
        if (stuffedCrust) {
            p = p.add(new BigDecimal("7.00"));
        }
        if (doubleCheese) {
            p = p.add(size.equals("L") ? new BigDecimal("6.00") : new BigDecimal("4.00"));
        }
        if (jalapeno) {
            p = p.add(new BigDecimal("3.00"));
        }
        if (lunch) {
            p = p.multiply(new BigDecimal("0.75")).setScale(2, RoundingMode.HALF_UP);
        }
        return p;
    }

    public String description() {
        String d = name;
        if (size.equals("S")) {
            d += " 26 cm";
        } else if (size.equals("M")) {
            d += " 32 cm";
        } else {
            d += " 40 cm";
        }
        if (glutenFree) {
            d += ", ciasto bezglutenowe";
        }
        if (stuffedCrust) {
            d += ", brzeg z serem";
        }
        if (doubleCheese) {
            d += ", podwojny ser";
        }
        if (jalapeno) {
            d += ", jalapeno";
        }
        if (lunch) {
            d += " [lunch -25%]";
        }
        return d;
    }
}
