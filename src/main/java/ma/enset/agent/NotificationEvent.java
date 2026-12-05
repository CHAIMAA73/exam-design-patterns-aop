package ma.enset.agent;

import ma.enset.transaction.Transaction;

// Évènement transmis lors de la notification : nom de l'agent + transaction ajoutée
public class NotificationEvent {
    private final String agentName;
    private final Transaction transaction;

    public NotificationEvent(String agentName, Transaction transaction) {
        this.agentName = agentName;
        this.transaction = transaction;
    }

    public String getAgentName() {
        return agentName;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    @Override
    public String toString() {
        return "NotificationEvent{agent='" + agentName + "', " + transaction + "}";
    }
}