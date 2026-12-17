package pl.training.exercises.m4.ex02_parking.solution;

public record Operator(String name, String taxId, String phone) {

    public String nameWithTaxId() {
        return name + ", NIP " + taxId;
    }

    public String nameWithPhone() {
        return name + ", tel. " + phone;
    }
}
