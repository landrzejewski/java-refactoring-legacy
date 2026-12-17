package pl.training.examples.structural.bridge;

import pl.training.examples.structural.bridge.MessageSender;

public class SmsSender implements MessageSender {

    @Override
    public void send(String recipient, String content) {
        System.out.println("SMS to " + recipient + ": " + content);
    }

}
