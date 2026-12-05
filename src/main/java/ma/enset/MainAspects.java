package ma.enset;

import ma.enset.agent.Agent;
import ma.enset.aspects.SecurityContext;
import ma.enset.container.Container;
import ma.enset.display.EcranHdmi;
import ma.enset.transaction.Transaction;
import ma.enset.transaction.TransactionType;

public class MainAspects {
    public static void main(String[] args) {
        System.out.println("===== Q6 : Test des aspects =====");
        SecurityContext.authenticate("admin", "1234");
        Container container = Container.getInstance();
        container.brancher(new EcranHdmi());

        Agent agent1 = new Agent("Agent1");
        container.addAgent(agent1);
        agent1.addTransaction(Transaction.builder().id("T1").montant(1000).type(TransactionType.VENTE).build());
        agent1.addTransaction(Transaction.builder().id("T2").montant(5000).type(TransactionType.VENTE).build());
        agent1.addTransaction(Transaction.builder().id("T3").montant(700).type(TransactionType.ACHAT).build());

        System.out.println("\n--- a. Aspect @Log ---");
        System.out.println("Plus grande transaction : " + agent1.getMaxTransaction());
        container.afficher();

        System.out.println("\n--- b. Aspect @Cachable ---");
        Agent agent2 = new Agent("Agent2");
        agent2.addTransaction(Transaction.builder().id("T5").montant(2000).type(TransactionType.VENTE).build());
        agent2.addTransaction(Transaction.builder().id("T6").montant(6000).type(TransactionType.ACHAT).build());
        System.out.println("1er appel : " + agent2.getMaxTransaction());
        System.out.println("2e appel  : " + agent2.getMaxTransaction());
        System.out.println("3e appel  : " + agent2.getMaxTransaction());
        System.out.println("Ajout d'une transaction de 9000 :");
        agent2.addTransaction(Transaction.builder().id("T7").montant(9000).type(TransactionType.VENTE).build());
        System.out.println("4e appel  : " + agent2.getMaxTransaction());

        System.out.println("\n--- c. Aspect @SecuredBy ---");
        SecurityContext.logout();
        executer("Sans authentification, afficher()", container::afficher);

        executer("Mauvais mot de passe", () -> SecurityContext.authenticate("user1", "0000"));

        SecurityContext.authenticate("user1", "1234");
        executer("user1 (USER) : afficher()", container::afficher);
        executer("user1 (USER) : addAgent()", () -> container.addAgent(new Agent("Agent3")));

        SecurityContext.authenticate("admin", "1234");
        executer("admin (ADMIN) : addAgent()", () -> container.addAgent(new Agent("Agent3")));
        executer("admin (ADMIN) : removeAgent()", () -> container.removeAgent("Agent3"));
    }

    private static void executer(String titre, Runnable action) {
        System.out.println(">> " + titre);
        try {
            action.run();
            System.out.println("   OK");
        } catch (SecurityException e) {
            System.out.println("   " + e.getMessage());
        }
    }
}