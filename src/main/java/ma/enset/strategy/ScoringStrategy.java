package ma.enset.strategy;

import ma.enset.agent.NotificationEvent;
import ma.enset.transaction.Transaction;
import ma.enset.transaction.TransactionType;

public class ScoringStrategy implements NotificationStrategy {
    private double solde = 0;

    @Override
    public void process(String receiverName, NotificationEvent event) {
        Transaction transaction = event.getTransaction();
        if (transaction.getType() == TransactionType.VENTE) {
            solde += transaction.getMontant();
        } else {
            solde -= transaction.getMontant();
        }
        System.out.println("[ScoringStrategy] " + receiverName + " : " + transaction.getType()
                + " de " + transaction.getMontant() + " chez " + event.getAgentName()
                + " => solde = " + solde);
    }

    public double getSolde() {
        return solde;
    }
}