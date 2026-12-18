package pl.training.exercises.m6.ex11_scanner_commands.solution;

import java.util.Map;

/** Polecenie skanera dla kodu dokładnego. */
interface ScanCommand {
    String execute(Map<String, String> params);
}
