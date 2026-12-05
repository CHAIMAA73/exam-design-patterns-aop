package ma.enset.container;

import ma.enset.agent.Agent;
import ma.enset.aspects.Log;
import ma.enset.aspects.SecuredBy;
import ma.enset.display.Hdmi;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Container {
    // Pattern Singleton : instance unique du conteneur
    private static Container instance;

    // Clé : nom de l'agent, valeur : l'agent
    private final Map<String, Agent> agents = new HashMap<>();
    // Afficheurs branchés via l'interface standard HDMI
    private final List<Hdmi> afficheurs = new ArrayList<>();

    private Container() {
        System.out.println("Création de l'instance unique du Container");
    }

    // synchronized : évite que deux threads créent chacun une instance
    public static synchronized Container getInstance() {
        if (instance == null) {
            instance = new Container();
        }
        return instance;
    }

    // ===== Gestion des agents =====
    @Log
    @SecuredBy(roles = {"ADMIN"})
    public void addAgent(Agent agent) {
        agents.put(agent.getName(), agent);
    }

    @SecuredBy(roles = {"ADMIN"})
    public void removeAgent(String name) {
        agents.remove(name);
    }

    public Agent findAgent(String name) {
        return agents.get(name);
    }

    public Map<String, Agent> getAgents() {
        return agents;
    }

    // ===== Gestion des afficheurs (HDMI) =====
    public void brancher(Hdmi afficheur) {
        afficheurs.add(afficheur);
    }

    public void debrancher(Hdmi afficheur) {
        afficheurs.remove(afficheur);
    }

    // Le conteneur délègue l'affichage de son état aux afficheurs branchés
    @Log
    @SecuredBy(roles = {"USER", "ADMIN"})
    public void afficher() {
        StringBuilder etat = new StringBuilder("Container : " + agents.size() + " agent(s)\n");
        for (Agent agent : agents.values()) {
            etat.append("  - ").append(agent.getName())
                    .append(" : ").append(agent.getTransactions().size()).append(" transaction(s)\n");
        }
        for (Hdmi afficheur : afficheurs) {
            afficheur.display(etat.toString());
        }
    }
}