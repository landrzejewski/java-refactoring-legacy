package pl.training.workshop.m5.s06_collapse_hierarchy;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s06_collapse_hierarchy.step2.NotificationCenter;

@DisplayName("m5/s06 step2")
final class Step2Test extends CollapseHierarchyContractTest {
    @Override
    protected NotificationService newService(Outbox outbox, Properties templates) {
        return new NotificationCenter(outbox, templates);
    }
}
