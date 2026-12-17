package pl.training.examples.creational.builder;

import pl.training.examples.creational.builder.GenericConnectionUrlBuilder;

public class MySqlConnectionUrlBuilder extends GenericConnectionUrlBuilder {

    private static final String PROTOCOL = "mysql";
    private static final int PORT = 3306;

    public MySqlConnectionUrlBuilder() {
        connectionUrl.protocol = PROTOCOL;
        connectionUrl.port = PORT;
    }

}
