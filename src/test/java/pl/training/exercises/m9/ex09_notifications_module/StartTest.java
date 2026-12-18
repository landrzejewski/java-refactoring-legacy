package pl.training.exercises.m9.ex09_notifications_module;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m9.ex09_notifications_module.start.ShopApp;

@DisplayName("m9/ex09 start")
final class StartTest extends NotificationsModuleContractTest {
    @Override
    protected ShopOperations newShop() {
        ShopApp.resetAll();
        return new ShopApp();
    }

    @Override
    protected String variantPackage() {
        return EXERCISE + ".start";
    }
}
