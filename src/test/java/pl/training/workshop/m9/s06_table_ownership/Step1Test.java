package pl.training.workshop.m9.s06_table_ownership;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s06 step1")
final class Step1Test extends TableOwnershipContractTest {
    @Override
    protected ShopOperations newShop() {
        return new pl.training.workshop.m9.s06_table_ownership.step1.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s06_table_ownership.step1";
    }

    // zapisy przez właściciela; lojalność i raport jeszcze czytają cudze tabele
    @Override
    protected Set<String> foreignTables() {
        return Set.of("loyalty -> orders", "reports -> loyalty_points", "reports -> orders");
    }

    @Override
    protected Set<String> codeDependencies() {
        return Set.of("loyalty -> orders", "orders -> loyalty");
    }

    @Override
    protected boolean reportsKnowStatusCodes() {
        return true;
    }
}
