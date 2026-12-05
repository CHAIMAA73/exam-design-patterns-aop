package ma.enset;

import ma.enset.agent.Agent;
import ma.enset.strategy.HistoryStrategy;
import ma.enset.strategy.ScoringStrategy;
import ma.enset.transaction.Transaction;
import ma.enset.transaction.TransactionType;

public class MainAgent {
    public static void main(String[] args) {
        System.out.println("===== Q3 : Test de la classe Agent (Observer + Strategy) =====");
        Agent agent1 = new Agent("Agent1");
        Agent agent2 = new Agent("Agent2");
        Agent agent3 = new Agent("Agent3");

        // Agent2 et Agent3 souscrivent chez Agent1 : ils deviennent ses observateurs
        agent1.subscribe(agent2);
        agent1.subscribe(agent3);

        System.out.println("\n--- 1. Stratégie par défaut ---");
        agent1.addTransaction(Transaction.builder().id("T1").montant(1000).type(TransactionType.VENTE).build());

        System.out.println("\n--- 2. Changement de stratégie à l'exécution ---");
        ScoringStrategy scoring = new ScoringStrategy();
        HistoryStrategy history = new HistoryStrategy();
        agent2.setStrategy(scoring);
        agent3.setStrategy(history);
        agent1.addTransaction(Transaction.builder().id("T2").montant(3000).type(TransactionType.VENTE).build());
        agent1.addTransaction(Transaction.builder().id("T3").montant(500).type(TransactionType.ACHAT).build());

        System.out.println("\nSolde calculé par Agent2 (ScoringStrategy) : " + scoring.getSolde());
        System.out.println("Historique d'Agent3 (HistoryStrategy) :");
        history.getHistory().forEach(e -> System.out.println("   - " + e));

        System.out.println("\n--- 3. Désabonnement d'Agent3 ---");
        agent1.unsubscribe(agent3);
        agent1.addTransaction(Transaction.builder().id("T4").montant(200).type(TransactionType.ACHAT).build());

        System.out.println("\n--- 4. Affichage de l'agent et transaction la plus grande ---");
        agent1.afficher();
        System.out.println("Transaction de plus grand montant : " + agent1.getMaxTransaction());
    }
}