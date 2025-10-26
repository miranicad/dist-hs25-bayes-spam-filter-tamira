package org;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

public class SpamFilter {
    HashMap<String, Integer> spamMap = new HashMap<>();
    HashMap<String, Integer> hamMap = new HashMap<>();
    public int totalSpamMails;
    public int totalHamMails;
    private double alpha;

    // Lese alle E-Mails / Files aus dem Ordner
    public void extractMails(String folderPath, boolean isSpam) {
        File folder = new File (folderPath);
        File [] files = folder.listFiles();
        if (files == null) {
            System.err.println("Fehler: Ordner nicht gefunden oder nicht lesbar: " + folderPath);
            return;
        }
        for (File file : files) {
            if (file != null) {
                readSingleFile(file, isSpam);
            }
        }

    }
// Einzelnes E-Mail lesen, Wort pro File kommt nur 1 mal vor.
    private void readSingleFile(File file, boolean isSpam){
            try {
                String text = Files.readString(file.toPath(), java.nio.charset.StandardCharsets.ISO_8859_1);
                Set<String> uniqueWords = getUniqueWords(text);
                updateWordCounts(uniqueWords,isSpam);
                    if (isSpam) {
                        totalSpamMails++;
                    } else {
                        totalHamMails++;
                    }
            } catch (Exception e) {
                System.err.println("Fehler beim Verarbeiten von: " + file.getName());
            }
        }
// Anzahl Wörter in Maps updaten
    private void updateWordCounts(Set<String> uniqueWords, boolean isSpam) {
        for (String word : uniqueWords) {
            if (isSpam) {
                spamMap.put(word, spamMap.getOrDefault(word, 0) + 1);
            } else {
                hamMap.put(word, hamMap.getOrDefault(word, 0) + 1);
            }
        }
    }
// Aufteilung der Wörter getrennt durch Leerzeichen
    private Set<String> getUniqueWords(String text) {
            String[] words = text.split(" ");
            Set<String> uniqueWord = new HashSet<>();

            for (String word : words) {
                if (word != null && !word.isEmpty()) {
                    word = word.toLowerCase().replaceAll("[^a-zA-Zäöüß]", "");
                    if(!word.isEmpty()){
                        uniqueWord.add(word);
                    }
                }
            }
            return uniqueWord;
        }
// Glättung falls nicht in Spam oder nicht im Ham
    public void notInSpamHam(double alpha){
        this.alpha = alpha;
        for (String word : hamMap.keySet()) {
            if (!spamMap.containsKey(word)) {
                spamMap.put(word, 0);
            }
        }
        for (String word : spamMap.keySet()) {
            if (!hamMap.containsKey(word)) {
                hamMap.put(word, 0);
            }
        }

    }
    // Ausrechnung der Wahrscheinlichkeit für Spam eines Wortes
        public double spamProbability (String word) {
        int value = spamMap.getOrDefault(word,0);
            double effectiveCount = (value == 0) ? alpha : value;
            return effectiveCount / (double) totalSpamMails;
    }

// Ausrechnung der Wahrscheinlichkeit für Ham eines Wortes
    public double hamProbability (String word){
        int value = hamMap.getOrDefault(word,0);
        double effectiveCount = (value == 0) ? alpha : value;
        return effectiveCount / (double) totalHamMails;
    }
// Zusammenführung der Wahrscheinlichkeit -> Bayers
    public double probability (String emailText){
        double totalSpamProbability = 1.0;
        double totalHamProbability = 1.0;
        Set<String> wordsInEmail = getUniqueWords(emailText);

        for (String word : wordsInEmail) {
            double ps = spamProbability(word);
            double ph = hamProbability(word);
            if(ps == 0.0 && ph == 0.0) continue;
                totalSpamProbability *= ps;
                totalHamProbability *= ph;

                double sum = totalSpamProbability + totalHamProbability;
                if(sum > 0 && sum <1e-100){
                    totalSpamProbability /= sum;
                    totalHamProbability /= sum;
                }
        }
        double sum = totalSpamProbability + totalHamProbability;
        if(sum == 0.0) return 0.5;

        return totalSpamProbability / sum;

    }

    public void calculateProbability(double alpha, double threshold, String testFolderPath, boolean actuallySpam) {
        reset();
        extractMails("data/ham-anlern", false);
        extractMails("data/spam-anlern", true);
        notInSpamHam(alpha);

        File folder = new File(testFolderPath);
        File[] files = folder.listFiles();
        if (files == null) return;

        int correct = 0;
        int total = files.length;

        for(File file : files){
            try {
                String text = Files.readString(file.toPath(), StandardCharsets.ISO_8859_1);
                double pSpamProbability = probability(text);
                boolean predictedSpam = pSpamProbability >= threshold;

                if(predictedSpam == actuallySpam){
                    correct++;
                }
            } catch (Exception e){
                System.err.println("Fehler beim Verarbeiten von: " + file.getName());
            }
        }
        double accuracy = (double) correct / total * 100.0;
        System.out.printf("α = %.3f, threshold = %.2f → %.2f%% korrekt klassifiziert (%d von %d)%n",
                alpha, threshold, accuracy, correct, total);

    }
    void reset() {
        spamMap.clear();
        hamMap.clear();
        totalSpamMails = 0;
        totalHamMails = 0;
    }

}
