package ma.enset.strategy;

import ma.enset.agent.NotificationEvent;

public class DefaultStrategy implements NotificationStrategy {
    @Override
    public void process(String receiverName, NotificationEvent event) {
        System.out.println("[DefaultStrategy] " + receiverName + " a reçu une notification de "
                + event.getAgentName() + " : " + event.getTransaction());
    }
}