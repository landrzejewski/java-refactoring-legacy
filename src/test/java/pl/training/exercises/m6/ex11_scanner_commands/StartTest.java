package pl.training.exercises.m6.ex11_scanner_commands;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex11 start")
final class StartTest extends ScanStationContractTest {
    @Override
    protected ScanStation newStation(Stock stock) {
        return new pl.training.exercises.m6.ex11_scanner_commands.start.ScannerTerminal(stock);
    }
}
