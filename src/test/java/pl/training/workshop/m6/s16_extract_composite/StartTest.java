package pl.training.workshop.m6.s16_extract_composite;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m6.s16_extract_composite.start.FeatureList;
import pl.training.workshop.m6.s16_extract_composite.start.PageEditor;
import pl.training.workshop.m6.s16_extract_composite.start.PageSection;
import pl.training.workshop.m6.s16_extract_composite.start.Paragraph;

@DisplayName("m6/s16 start")
final class StartTest extends PageBlocksContractTest {
    @Override
    protected Block paragraph(String text) {
        return new Paragraph(text);
    }

    @Override
    protected Block section(String title) {
        return new PageSection(title);
    }

    @Override
    protected void addToSection(Block section, Block child) {
        ((PageSection) section).add(child);
    }

    @Override
    protected List<Block> sectionChildren(Block section) {
        return ((PageSection) section).children();
    }

    @Override
    protected Block featureList() {
        return new FeatureList();
    }

    @Override
    protected void addToFeatureList(Block list, Block item) {
        ((FeatureList) list).add(item);
    }

    @Override
    protected List<Block> featureItems(Block list) {
        return ((FeatureList) list).items();
    }

    @Override
    protected void appendDisclaimer(Block section) {
        new PageEditor().appendDisclaimer((PageSection) section);
    }
}
