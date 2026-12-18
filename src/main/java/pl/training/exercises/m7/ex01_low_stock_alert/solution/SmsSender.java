package pl.training.exercises.m7.ex01_low_stock_alert.solution;

/** Wyodrębniony interfejs: tylko metoda, której używa zadanie (ISP). */
public interface SmsSender {
    void send(String phone, String text);
}
