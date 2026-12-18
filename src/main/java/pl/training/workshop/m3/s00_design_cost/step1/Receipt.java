package pl.training.workshop.m3.s00_design_cost.step1;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m3.s00_design_cost.Line;

/** Paragon. Nie zna stawek ani liter PTU - pyta {@link TaxPolicy}. */
class Receipt {
    private final TaxPolicy tax;

    Receipt(TaxPolicy tax) {
        this.tax = tax;
    }

    List<String> print(List<Line> lines) {
        List<String> out = new ArrayList<>();
        for (Line line : lines) {
            out.add(line.name() + " x" + line.quantity() + " " + tax.gross(line) + " " + tax.ptuLetter(line.category()));
        }
        return out;
    }
}
