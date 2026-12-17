package pl.training.examples.structural.facade;

import pl.training.examples.structural.facade.FirstService;
import pl.training.examples.structural.facade.SecondService;

public class Facade {
    private final FirstService firstService;
    private final SecondService secondService;

    public void run() {
        firstService.run();
        secondService.run();
    }

    public Facade(final FirstService firstService, final SecondService secondService) {
        this.firstService = firstService;
        this.secondService = secondService;
    }
}
