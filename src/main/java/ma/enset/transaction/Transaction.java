package ma.enset.transaction;

import java.time.LocalDate;

public class Transaction {
    private String id;
    private LocalDate date;
    private double montant;
    private TransactionType type;

    // Constructeur privé : une transaction se crée uniquement via le Builder
    private Transaction() {
    }

    public static TransactionBuilder builder() {
        return new TransactionBuilder();
    }

    public String getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getMontant() {
        return montant;
    }

    public TransactionType getType() {
        return type;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id='" + id + '\'' +
                ", date=" + date +
                ", montant=" + montant +
                ", type=" + type +
                '}';
    }

    // Pattern Builder : classe statique interne qui construit une Transaction
    public static class TransactionBuilder {
        private Transaction transaction = new Transaction();

        public TransactionBuilder id(String id) {
            transaction.id = id;
            return this;
        }

        public TransactionBuilder date(LocalDate date) {
            transaction.date = date;
            return this;
        }

        public TransactionBuilder montant(double montant) {
            transaction.montant = montant;
            return this;
        }

        public TransactionBuilder type(TransactionType type) {
            transaction.type = type;
            return this;
        }

        public Transaction build() {
            if (transaction.id == null || transaction.id.isBlank()) {
                throw new IllegalStateException("L'id de la transaction est obligatoire");
            }
            if (transaction.type == null) {
                throw new IllegalStateException("Le type de la transaction (VENTE ou ACHAT) est obligatoire");
            }
            if (transaction.montant <= 0) {
                throw new IllegalStateException("Le montant doit être strictement positif");
            }
            if (transaction.date == null) {
                transaction.date = LocalDate.now(); // valeur par défaut : date du jour
            }
            return transaction;
        }
    }
}