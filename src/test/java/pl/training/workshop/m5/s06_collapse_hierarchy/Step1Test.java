package pl.training.workshop.m5.s06_collapse_hierarchy;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s06_collapse_hierarchy.step1.NotificationCenter;

@DisplayName("m5/s06 step1")
final class Step1Test extends CollapseHierarchyContractTest {
    @Override
    protected NotificationService newService(Outbox outbox, Properties templates) {
        return new NotificationCenter(outbox, templates);
    }
}
