package ma.enset.agent;

import ma.enset.aspects.Cachable;
import ma.enset.aspects.Log;
import ma.enset.strategy.DefaultStrategy;
import ma.enset.strategy.NotificationStrategy;
import ma.enset.transaction.Transaction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Un agent est à la fois Observable (il notifie ses abonnés) et Observer (il reçoit les notifications)
public class Agent implements Observable, Observer {
    private final String name;
    private final List<Transaction> transactions = new ArrayList<>();
    private final List<Observer> observers = new ArrayList<>();
    // Pattern Strategy : stratégie par défaut, modifiable à l'exécution
    private NotificationStrategy strategy = new DefaultStrategy();

    public Agent(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void setStrategy(NotificationStrategy strategy) {
        this.strategy = strategy;
    }

    public NotificationStrategy getStrategy() {
        return strategy;
    }

    // ===== Observer : souscription et notification =====
    @Override
    public void subscribe(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void unsubscribe(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(NotificationEvent event) {
        for (Observer observer : observers) {
            observer.update(event);
        }
    }

    @Override
    public void update(NotificationEvent event) {
        // La mise à jour est déléguée à la stratégie courante
        strategy.process(name, event);
    }

    // ===== Opérations de l'agent =====
    @Log
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
        notifyObservers(new NotificationEvent(name, transaction));
    }

    public void afficher() {
        System.out.println("Agent " + name + " (" + transactions.size() + " transactions) :");
        transactions.forEach(t -> System.out.println("   - " + t));
    }

    @Log
    @Cachable
    public Transaction getMaxTransaction() {
        return transactions.stream()
                .max(Comparator.comparingDouble(Transaction::getMontant))
                .orElse(null);
    }

    @Override
    public String toString() {
        return "Agent{name='" + name + "', transactions=" + transactions.size() + "}";
    }
}