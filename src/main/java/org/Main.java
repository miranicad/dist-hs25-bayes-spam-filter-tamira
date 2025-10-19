package org;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        SpamFilter filter = new SpamFilter();
        filter.extractMails("data/ham-anlern", false);
        filter.extractMails("data/spam-anlern", true);




    }
}