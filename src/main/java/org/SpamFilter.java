package org;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

public class SpamFilter {
    HashMap<String, Integer> spamMap = new HashMap<>();
    HashMap<String, Integer> hamMap = new HashMap<>();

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
            if (file == null || !file.isFile()) {
                continue;
            }
            try {
                // ISO_8859_1 kann alle Byte-Werte lesen
                String text = Files.readString(file.toPath(), java.nio.charset.StandardCharsets.ISO_8859_1);
                String[] words = text.split(" ");
                Set<String> uniqueWord = new HashSet<>(Arrays.asList(words));

                for (String word : uniqueWord) {
                    if (word == null || word.isEmpty()) {
                        continue;
                    }
                    if (isSpam) {
                        spamMap.put(word, spamMap.getOrDefault(word, 0) + 1);
                    } else {
                        hamMap.put(word, hamMap.getOrDefault(word, 0) + 1);
                    }
                }
            } catch (Exception e) {
                System.err.println("Fehler beim Verarbeiten von: " + file.getName());
            }
        }
    }
}
