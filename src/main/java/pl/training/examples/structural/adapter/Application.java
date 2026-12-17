package pl.training.examples.structural.adapter;

import pl.training.examples.structural.adapter.AirConditioningController;
import pl.training.examples.structural.adapter.TemperatureControllerAdapter;

public class Application {

    public static void main(String[] args) {
        var temperatureController = new TemperatureControllerAdapter(new AirConditioningController());
        //------------------------------------------------------------
        temperatureController.temperatureUp(10);
    }

}
