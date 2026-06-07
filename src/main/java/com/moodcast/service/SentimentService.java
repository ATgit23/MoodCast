package com.moodcast.service;

import java.util.*;

public class SentimentService {

    private static final Map<String, Integer> POSITIVE = new HashMap<>();
    private static final Map<String, Integer> NEGATIVE = new HashMap<>();
    private static final List<String> NEGATIONS        = new ArrayList<>();
    private static final Map<String, Double> INTENSIFIERS = new HashMap<>();

    static {
        // Positive words → score
        POSITIVE.put("happy",      3); POSITIVE.put("joyful",     3);
        POSITIVE.put("ecstatic",   4); POSITIVE.put("amazing",    3);
        POSITIVE.put("wonderful",  3); POSITIVE.put("great",      2);
        POSITIVE.put("good",       1); POSITIVE.put("love",       3);
        POSITIVE.put("excited",    3); POSITIVE.put("fantastic",  3);
        POSITIVE.put("blessed",    2); POSITIVE.put("grateful",   2);
        POSITIVE.put("cheerful",   2); POSITIVE.put("peaceful",   2);
        POSITIVE.put("hopeful",    2); POSITIVE.put("proud",      2);
        POSITIVE.put("calm",       1); POSITIVE.put("content",    1);
        POSITIVE.put("glad",       2); POSITIVE.put("excellent",  3);
        POSITIVE.put("thrilled",   3); POSITIVE.put("delighted",  3);
        POSITIVE.put("optimistic", 2); POSITIVE.put("energetic",  2);

        // Negative words → score
        NEGATIVE.put("sad",          -2); NEGATIVE.put("depressed",  -4);
        NEGATIVE.put("awful",        -3); NEGATIVE.put("terrible",   -3);
        NEGATIVE.put("hate",         -3); NEGATIVE.put("angry",      -3);
        NEGATIVE.put("frustrated",   -2); NEGATIVE.put("miserable",  -4);
        NEGATIVE.put("lonely",       -2); NEGATIVE.put("anxious",    -2);
        NEGATIVE.put("stressed",     -2); NEGATIVE.put("hopeless",   -4);
        NEGATIVE.put("tired",        -1); NEGATIVE.put("bored",      -1);
        NEGATIVE.put("upset",        -2); NEGATIVE.put("worried",    -2);
        NEGATIVE.put("nervous",      -2); NEGATIVE.put("overwhelmed",-3);
        NEGATIVE.put("scared",       -2); NEGATIVE.put("hurt",       -2);
        NEGATIVE.put("broken",       -3); NEGATIVE.put("empty",      -3);
        NEGATIVE.put("worthless",    -4); NEGATIVE.put("lost",       -2);

        // Negation words — reverse the next word's score
        NEGATIONS.addAll(Arrays.asList(
                "not", "never", "no", "don't", "doesnt",
                "didn't", "won't", "cant", "cannot", "isnt",
                "arent", "wasnt", "werent"
        ));

        // Intensifiers — multiply next word's score
        INTENSIFIERS.put("very",       1.5);
        INTENSIFIERS.put("extremely",  2.0);
        INTENSIFIERS.put("really",     1.5);
        INTENSIFIERS.put("so",         1.3);
        INTENSIFIERS.put("absolutely", 2.0);
        INTENSIFIERS.put("totally",    1.5);
        INTENSIFIERS.put("quite",      1.2);
        INTENSIFIERS.put("somewhat",   0.7);
        INTENSIFIERS.put("little",     0.5);
        INTENSIFIERS.put("slightly",   0.6);
    }

    public String analyze(String text) {
        if (text == null || text.trim().isEmpty()) return "neutral";

        // Clean and split input
        String[] words = text.toLowerCase()
                .replaceAll("[^a-zA-Z\\s']", " ")
                .split("\\s+");

        double totalScore = 0;
        boolean negate    = false;
        double intensity  = 1.0;

        for (String word : words) {

            if (NEGATIONS.contains(word)) {
                negate = true;
                continue;
            }

            if (INTENSIFIERS.containsKey(word)) {
                intensity = INTENSIFIERS.get(word);
                continue;
            }

            if (POSITIVE.containsKey(word)) {
                double score = POSITIVE.get(word) * intensity;
                totalScore  += negate ? -score : score;
                negate = false; intensity = 1.0;

            } else if (NEGATIVE.containsKey(word)) {
                double score = NEGATIVE.get(word) * intensity;
                totalScore  += negate ? -score : score;
                negate = false; intensity = 1.0;
            }
        }

        // Map final score to mood category
        if      (totalScore >=  6) return "very_positive";
        else if (totalScore >=  2) return "positive";
        else if (totalScore >= -1) return "neutral";
        else if (totalScore >= -5) return "negative";
        else                       return "very_negative";
    }
}