package ma.enset;

import ma.enset.transaction.Transaction;
import ma.enset.transaction.TransactionType;

import java.time.LocalDate;

public class MainTransaction {
    public static void main(String[] args) {
        System.out.println("===== Q2 : Test de la classe Transaction (pattern Builder) =====");

        Transaction t1 = Transaction.builder()
                .id("T1")
                .date(LocalDate.of(2026, 12, 1))
                .montant(1500)
                .type(TransactionType.VENTE)
                .build();
        System.out.println("Transaction complète : " + t1);

        Transaction t2 = Transaction.builder()
                .id("T2")
                .montant(800)
                .type(TransactionType.ACHAT)
                .build();
        System.out.println("Sans date (date du jour par défaut) : " + t2);

        try {
            Transaction.builder().id("T3").montant(500).build();
        } catch (IllegalStateException e) {
            System.out.println("Transaction sans type : " + e.getMessage());
        }

        try {
            Transaction.builder().id("T4").montant(-200).type(TransactionType.VENTE).build();
        } catch (IllegalStateException e) {
            System.out.println("Montant négatif : " + e.getMessage());
        }
    }
}