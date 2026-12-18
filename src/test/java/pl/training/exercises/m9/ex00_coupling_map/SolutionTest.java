package pl.training.exercises.m9.ex00_coupling_map;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/ex00 solution")
final class SolutionTest extends CouplingMapContractTest {
    @Override
    protected Shop newShop(Database db) {
        return new pl.training.exercises.m9.ex00_coupling_map.solution.ShopApp(db);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m9.ex00_coupling_map.solution";
    }

    @Override
    protected CouplingDocumentation documentation() {
        return new pl.training.exercises.m9.ex00_coupling_map.solution.CouplingMap();
    }
}
