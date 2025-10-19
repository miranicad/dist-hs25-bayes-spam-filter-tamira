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
            Set<String> uniqueWord = new HashSet<>(Arrays.asList(words));

            for (String word : uniqueWord) {
                if (word != null) {
                    uniqueWord.add(word);
                }
            }
            return uniqueWord;
        }

    public double spamProbability (String word) {
        double probability = 0.0;


        return probability;

    }
    public double hamProbability (String word){
        double probability = 0.0;

        return probability;
    }

    public double probability (String word){
        double probability = 0.0;
       probability = spamProbability(word) / (spamProbability(word) + hamProbability(word));
       return probability;
    }
}
