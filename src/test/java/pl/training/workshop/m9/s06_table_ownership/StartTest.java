package pl.training.workshop.m9.s06_table_ownership;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s06 start")
final class StartTest extends TableOwnershipContractTest {
    @Override
    protected ShopOperations newShop() {
        return new pl.training.workshop.m9.s06_table_ownership.start.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s06_table_ownership.start";
    }

    // stan bazowy: każdy moduł zna cudze tabele, a importów między modułami nie ma wcale
    @Override
    protected Set<String> foreignTables() {
        return Set.of("loyalty -> orders", "orders -> loyalty_points", "reports -> loyalty_points", "reports -> orders");
    }

    @Override
    protected Set<String> codeDependencies() {
        return Set.of();
    }

    @Override
    protected boolean reportsKnowStatusCodes() {
        return true;
    }
}
