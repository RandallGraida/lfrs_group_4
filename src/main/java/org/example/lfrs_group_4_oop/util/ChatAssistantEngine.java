package org.example.lfrs_group_4_oop.util;

import org.example.lfrs_group_4_oop.entity.Item;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ChatAssistantEngine {

    // 🧠 THE GOLEM'S BRAIN: Conceptual word associations
    private static final Map<String, String[]> CONCEPT_GROUPS = Map.of(
            "phone", new String[]{"phone", "iphone", "smartphone", "cellphone", "mobile", "telephone", "android"},
            "headphones", new String[]{"headphones", "headphone", "earbuds", "earphones", "airpods", "pods", "audio"},
            "calculator", new String[]{"calculator", "calc", "scientific", "casio"},
            "id", new String[]{"id", "card", "badge", "lanyard", "identification"}
    );

    public ChatAssistantEngine() {
        // Simple, lightweight, completely local golem
    }

    /**
     * Finds item possibilities by running query words through a fuzzy tolerance framework.
     */
    public List<Item> searchDatabasePossibilities(String userQuery, List<Item> allItems, double threshold) {
        List<Item> matchingResults = new ArrayList<>();

        if (userQuery == null || userQuery.trim().isEmpty()) {
            return matchingResults;
        }

        Set<String> queryTokens = tokenize(userQuery);

        for (Item item : allItems) {
            String corpusText = String.format("%s %s %s",
                    item.getTitle() != null ? item.getTitle() : "",
                    item.getDescription() != null ? item.getDescription() : "",
                    item.getLocation() != null ? item.getLocation() : ""
            );
            Set<String> corpusTokens = tokenize(corpusText);

            // Calculate our custom fuzzy concept score
            double finalScore = calculateFuzzyConceptScore(queryTokens, corpusTokens);

            // A lower threshold (like 0.25 - 0.35) works perfectly for this golem
            if (finalScore >= threshold) {
                matchingResults.add(item);
            }
        }

        return matchingResults;
    }

    /**
     * Determines similarity by checking if words are conceptually linked OR physically close in spelling.
     */
    private double calculateFuzzyConceptScore(Set<String> queryWords, Set<String> corpusWords) {
        double matches = 0;

        for (String qWord : queryWords) {
            boolean wordMatched = false;

            for (String cWord : corpusWords) {
                // 1. Direct match or plural/singular stem check (e.g., "headphone" vs "headphones")
                if (qWord.equals(cWord) || qWord.startsWith(cWord) || cWord.startsWith(qWord)) {
                    matches += 1.0;
                    wordMatched = true;
                    break;
                }

                // 2. Fuzzy Spell Check (Levenshtein Distance)
                // Allows 1 typo for short words, 2 typos for long words (e.g., "iphnoe" matches "iphone")
                int maxTypos = qWord.length() > 5 ? 2 : 1;
                if (getLevenshteinDistance(qWord, cWord) <= maxTypos) {
                    matches += 0.8; // Minor penalty for fuzzy spelling match
                    wordMatched = true;
                    break;
                }

                // 3. Concept Group Mapping
                // If query is "phone" and database has "iphone", look up if they share a cluster
                if (areWordsConceptuallyLinked(qWord, cWord)) {
                    matches += 0.9;
                    wordMatched = true;
                    break;
                }
            }
        }

        return matches / Math.max(queryWords.size(), 1);
    }

    /**
     * Checks if two different words belong to the same core product category tree.
     */
    private boolean areWordsConceptuallyLinked(String w1, String w2) {
        for (String[] group : CONCEPT_GROUPS.values()) {
            boolean containsW1 = false;
            boolean containsW2 = false;
            for (String word : group) {
                if (word.equals(w1)) containsW1 = true;
                if (word.equals(w2)) containsW2 = true;
            }
            if (containsW1 && containsW2) {
                return true; // They belong to the same family tree!
            }
        }
        return false;
    }

    /**
     * Standard Levenshtein Distance Algorithm (Completely native Java math)
     */
    public double calculateSemanticSimilarity(String textA, String textB) {
        // Kept public so your ChatPopupController sorting hierarchy doesn't break!
        Set<String> tokensA = tokenize(textA);
        Set<String> tokensB = tokenize(textB);
        return calculateFuzzyConceptScore(tokensA, tokensB);
    }

    private int getLevenshteinDistance(String s1, String s2) {
        int[] costs = new int[s2.length() + 1];
        for (int i = 0; i <= s1.length(); i++) {
            int lastValue = i;
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) costs[j] = j;
                else {
                    if (j > 0) {
                        int newValue = costs[j - 1];
                        if (s1.charAt(i - 1) != s2.charAt(j - 1))
                            newValue = Math.min(Math.min(newValue, lastValue), costs[j]) + 1;
                        costs[j - 1] = lastValue;
                        lastValue = newValue;
                    }
                }
            }
            if (i > 0) costs[s2.length()] = lastValue;
        }
        return costs[s2.length()];
    }

    private Set<String> tokenize(String text) {
        Set<String> tokens = new HashSet<>();
        if (text == null) return tokens;

        String normalized = text.toLowerCase()
                .replaceAll("(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)", " ");

        String[] words = normalized.split("[\\s\\p{Punct}]+");
        Set<String> stopWords = Set.of("is", "at", "to", "my", "in", "on", "the", "a", "an", "for", "and", "bro");

        for (String word : words) {
            if (word.length() > 1 && !stopWords.contains(word)) {
                tokens.add(word);
            }
        }
        return tokens;
    }
}