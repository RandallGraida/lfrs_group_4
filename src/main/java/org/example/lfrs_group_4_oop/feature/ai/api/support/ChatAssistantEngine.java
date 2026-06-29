package org.example.lfrs_group_4_oop.feature.ai.api.support;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ChatAssistantEngine {

    private static final Map<String, String[]> CONCEPT_GROUPS = Map.of(
            "phone", new String[]{"phone", "iphone", "smartphone", "cellphone", "mobile", "telephone", "android"},
            "headphones", new String[]{"headphones", "headphone", "earbuds", "earphones", "airpods", "pods", "audio"},
            "calculator", new String[]{"calculator", "calc", "scientific", "casio"},
            "id", new String[]{"id", "card", "badge", "lanyard", "identification"}
    );

    public ChatAssistantEngine() {
    }

    public List<Item> searchDatabasePossibilities(String userQuery, List<Item> allItems, double threshold) {
        if (userQuery == null || userQuery.trim().isEmpty()) {
            return new ArrayList<>();
        }

        Set<String> queryTokens = tokenize(userQuery);

        class ScoredItem {
            final Item item;
            final double score;

            ScoredItem(Item item, double score) {
                this.item = item;
                this.score = score;
            }
        }

        List<ScoredItem> scoredItems = new ArrayList<>();

        for (Item item : allItems) {
            String corpusText = String.format("%s %s %s",
                    item.getTitle() != null ? item.getTitle() : "",
                    item.getDescription() != null ? item.getDescription() : "",
                    item.getLocation() != null ? item.getLocation() : ""
            );
            Set<String> corpusTokens = tokenize(corpusText);
            double finalScore = calculateFuzzyConceptScore(queryTokens, corpusTokens);

            if (finalScore >= threshold) {
                scoredItems.add(new ScoredItem(item, finalScore));
            }
        }

        scoredItems.sort((a, b) -> Double.compare(b.score, a.score));

        List<Item> sortedItems = new ArrayList<>();
        for (ScoredItem scoredItem : scoredItems) {
            sortedItems.add(scoredItem.item);
        }

        return sortedItems;
    }

    private double calculateFuzzyConceptScore(Set<String> queryWords, Set<String> corpusWords) {
        double matches = 0;

        for (String queryWord : queryWords) {
            for (String corpusWord : corpusWords) {
                if (queryWord.equals(corpusWord) || queryWord.startsWith(corpusWord) || corpusWord.startsWith(queryWord)) {
                    matches += 1.0;
                    break;
                }

                int maxTypos = queryWord.length() > 5 ? 2 : 1;
                if (getLevenshteinDistance(queryWord, corpusWord) <= maxTypos) {
                    matches += 0.8;
                    break;
                }

                if (areWordsConceptuallyLinked(queryWord, corpusWord)) {
                    matches += 0.9;
                    break;
                }
            }
        }

        return matches / Math.max(queryWords.size(), 1);
    }

    private boolean areWordsConceptuallyLinked(String wordA, String wordB) {
        for (String[] group : CONCEPT_GROUPS.values()) {
            boolean containsWordA = false;
            boolean containsWordB = false;
            for (String word : group) {
                if (word.equals(wordA)) {
                    containsWordA = true;
                }
                if (word.equals(wordB)) {
                    containsWordB = true;
                }
            }
            if (containsWordA && containsWordB) {
                return true;
            }
        }
        return false;
    }

    public double calculateSemanticSimilarity(String textA, String textB) {
        Set<String> tokensA = tokenize(textA);
        Set<String> tokensB = tokenize(textB);
        return calculateFuzzyConceptScore(tokensA, tokensB);
    }

    private int getLevenshteinDistance(String left, String right) {
        int[] costs = new int[right.length() + 1];
        for (int i = 0; i <= left.length(); i++) {
            int lastValue = i;
            for (int j = 0; j <= right.length(); j++) {
                if (i == 0) {
                    costs[j] = j;
                } else if (j > 0) {
                    int newValue = costs[j - 1];
                    if (left.charAt(i - 1) != right.charAt(j - 1)) {
                        newValue = Math.min(Math.min(newValue, lastValue), costs[j]) + 1;
                    }
                    costs[j - 1] = lastValue;
                    lastValue = newValue;
                }
            }
            if (i > 0) {
                costs[right.length()] = lastValue;
            }
        }
        return costs[right.length()];
    }

    private Set<String> tokenize(String text) {
        Set<String> tokens = new HashSet<>();
        if (text == null) {
            return tokens;
        }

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
