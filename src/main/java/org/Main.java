package org;

public class Main {
    public static void main(String[] args) {
        // Beste Werte aus Kalibrierung (z. B. nach Tests ausgewählt)
        double alpha = 0.001;
        double threshold = 0.01;

        // ---- HAM-TEST ----
        SpamFilter hamFilter = new SpamFilter();
        System.out.println("=== Test auf HAM-Daten ===");
        hamFilter.calculateProbability(alpha, threshold, "data/ham-test", false);

        // ---- SPAM-TEST ----
        SpamFilter spamFilter = new SpamFilter();
        System.out.println("\n=== Test auf SPAM-Daten ===");
        spamFilter.calculateProbability(alpha, threshold, "data/spam-test", true);
    }
}
