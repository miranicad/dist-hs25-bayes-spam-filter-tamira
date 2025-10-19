package org;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

public class SpamFilter {
    HashMap<String, Integer> spamMap = new HashMap<>();
    HashMap<String, Integer> hamMap = new HashMap<>();
    public int totalSpamMails;
    public int totalHamMails;
    double probability = 0.0;

    public HashMap<String, Integer> getSpamMap() {
        return spamMap;
    }

    public void setSpamMap(HashMap<String, Integer> spamMap) {
        this.spamMap = spamMap;
    }

    public HashMap<String, Integer> getHamMap() {
        return hamMap;
    }

    public void setHamMap(HashMap<String, Integer> hamMap) {
        this.hamMap = hamMap;
    }


    public void extractMails(String folderPath, boolean isSpam) throws IOException {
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

    private void updateWordCounts(Set<String> uniqueWords, boolean isSpam) {
        for (String word : uniqueWords) {
            if (isSpam) {
                spamMap.put(word, spamMap.getOrDefault(word, 0) + 1);
            } else {
                hamMap.put(word, hamMap.getOrDefault(word, 0) + 1);
            }
        }
    }

    private Set<String> getUniqueWords(String text) {
            String[] words = text.split(" ");
            Set<String> uniqueWord = new HashSet<>();

            for (String word : words) {
                if (word != null && !word.isEmpty()) {
                    uniqueWord.add(word);
                }
            }
            return uniqueWord;
        }

    public void notInSpamHam(double alpha){
        for (String word : hamMap.keySet()) {
            if (!spamMap.containsKey(word)) {
                spamMap.put(word, (int)(alpha * totalSpamMails));
            }
        }
        for (String word : spamMap.keySet()) {
            if (!hamMap.containsKey(word)) {
                hamMap.put(word, (int)(alpha * totalHamMails));
            }
        }

    }
        public double spamProbability (String word) {
        double probability = 0.0;
        int value = spamMap.getOrDefault(word,0);
        probability = value / (double) totalSpamMails;

        return probability;
    }

    public double hamProbability (String word){
        double probability = 0.0;
        int value = hamMap.getOrDefault(word,0);
        probability = value / (double) totalHamMails;

        return probability;
    }

    public double probability (String emailText){
        double totalSpamProbability = 1.0;
        double totalHamProbability = 1.0;
        Set<String> wordsInEmail = getUniqueWords(emailText);

        for (String word : wordsInEmail) {
            totalSpamProbability *= spamProbability(word);
            totalHamProbability *= hamProbability(word);
        }

        return totalSpamProbability / (totalSpamProbability + totalHamProbability);

    }
}
