package ma.enset.strategy;

import ma.enset.agent.NotificationEvent;

public interface NotificationStrategy {
    void process(String receiverName, NotificationEvent event);
}