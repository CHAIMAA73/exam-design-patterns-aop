package ma.enset;

import ma.enset.agent.Agent;
import ma.enset.container.Container;
import ma.enset.display.EcranHdmi;
import ma.enset.display.EcranVga;
import ma.enset.display.VgaHdmiAdapter;
import ma.enset.display.VideoProjecteurHdmi;
import ma.enset.transaction.Transaction;
import ma.enset.transaction.TransactionType;

public class MainContainer {
    public static void main(String[] args) {
        System.out.println("===== Q4 : Test de la classe Container =====");

        System.out.println("\n--- 1. Singleton ---");
        Container container1 = Container.getInstance();
        Container container2 = Container.getInstance();
        System.out.println("container1 == container2 : " + (container1 == container2));

        System.out.println("\n--- 2. Ajout, recherche et suppression d'agents ---");
        Agent agent1 = new Agent("Agent1");
        Agent agent2 = new Agent("Agent2");
        Agent agent3 = new Agent("Agent3");
        agent1.addTransaction(Transaction.builder().id("T1").montant(1000).type(TransactionType.VENTE).build());
        agent1.addTransaction(Transaction.builder().id("T2").montant(400).type(TransactionType.ACHAT).build());
        agent2.addTransaction(Transaction.builder().id("T3").montant(2500).type(TransactionType.VENTE).build());
        container1.addAgent(agent1);
        container1.addAgent(agent2);
        container2.addAgent(agent3); // même conteneur
        System.out.println("Nombre d'agents : " + container1.getAgents().size());
        System.out.println("Recherche de Agent2 : " + container1.findAgent("Agent2"));
        container1.removeAgent("Agent3");
        System.out.println("Après suppression de Agent3 : " + container1.getAgents().keySet());
        System.out.println("Recherche de Agent3 : " + container1.findAgent("Agent3"));

        System.out.println("\n--- 3. Affichage délégué aux afficheurs HDMI ---");
        EcranHdmi ecranHdmi = new EcranHdmi();
        VideoProjecteurHdmi videoProjecteur = new VideoProjecteurHdmi();
        container1.brancher(ecranHdmi);
        container1.brancher(videoProjecteur);
        container1.afficher();

        System.out.println("--- 4. Écran VGA branché via l'adaptateur ---");
        container1.debrancher(ecranHdmi);
        container1.debrancher(videoProjecteur);
        // container1.brancher(new EcranVga()); // ERREUR de compilation : EcranVga n'implémente pas Hdmi
        container1.brancher(new VgaHdmiAdapter(new EcranVga()));
        container1.afficher();
    }
}