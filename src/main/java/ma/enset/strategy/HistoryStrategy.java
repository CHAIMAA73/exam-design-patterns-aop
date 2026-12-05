package ma.enset.strategy;

import ma.enset.agent.NotificationEvent;

import java.util.ArrayList;
import java.util.List;

public class HistoryStrategy implements NotificationStrategy {
    private final List<NotificationEvent> history = new ArrayList<>();

    @Override
    public void process(String receiverName, NotificationEvent event) {
        history.add(event);
        System.out.println("[HistoryStrategy] " + receiverName + " : notification enregistrée ("
                + history.size() + " dans l'historique)");
    }

    public List<NotificationEvent> getHistory() {
        return history;
    }
}