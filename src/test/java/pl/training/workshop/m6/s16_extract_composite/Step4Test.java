package pl.training.workshop.m6.s16_extract_composite;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m6.s16_extract_composite.step4.FeatureList;
import pl.training.workshop.m6.s16_extract_composite.step4.PageEditor;
import pl.training.workshop.m6.s16_extract_composite.step4.PageSection;
import pl.training.workshop.m6.s16_extract_composite.step4.Paragraph;

@DisplayName("m6/s16 step4")
final class Step4Test extends PageBlocksContractTest {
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

    @Override
    protected boolean sectionChildrenIsCopy() {
        return true;
    }
}
