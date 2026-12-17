package pl.training.exercises.m4.ex02_parking.solution;

public record Address(String street, String postalCode, String city) {

    public String line() {
        return street + ", " + postalCode + " " + city;
    }
}
