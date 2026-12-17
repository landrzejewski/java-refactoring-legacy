package pl.training.examples.behavioral.interpreter;

import pl.training.examples.behavioral.interpreter.BiOperator;

public class Minus implements BiOperator {

    @Override
    public double apply(double a, double b) {
        return a - b;
    }

}
