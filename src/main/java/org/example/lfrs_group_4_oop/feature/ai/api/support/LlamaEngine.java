package org.example.lfrs_group_4_oop.feature.ai.api.support;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;

public class LlamaEngine {
    private final String baseDir = System.getProperty("user.dir");
    private final String enginePath = baseDir + "/bin/llama-cli.exe";
    private final String modelPath = baseDir + "/bin/smollm2-360m-instruct-q4_k_m.gguf";

    private final StringBuilder contextHistory = new StringBuilder();

    public LlamaEngine(String dummy) {}

    public boolean detectIntent(String userQuery) {
        String gatePrompt = "System: Classify if the user is trying to find, look for, or reporting a lost/missing item. "
                + "Respond with exactly one character: '1' for yes, '0' for no/just chatting.\n"
                + "User: " + userQuery + "\n"
                + "Assistant:";

        List<String> command = List.of(
                enginePath, "-m", modelPath, "-p", gatePrompt, "-n", "1", "--no-display-prompt", "--log-disable");

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            StringBuilder fullOutput = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("t/s") || line.contains("print_timings")) {
                        break;
                    }
                    if (!line.trim().isEmpty()) {
                        fullOutput.append(line.trim());
                    }
                }
            }
            process.destroy();

            String token = fullOutput.toString().trim();
            System.out.println("🤖 [Dumbot Intent Log] Raw Predicted Token Sequence: '" + token + "'");
            return token.contains("1");
        } catch (Exception e) {
            System.err.println("Dumbot Hardware Engine execution block collapsed: " + e.getMessage());
            return false;
        }
    }

    public String generateNaturalResponse(String userQuery, List<Item> candidates) {
        if (contextHistory.length() > 1000) {
            contextHistory.setLength(0);
        }

        if (contextHistory.length() == 0) {
            contextHistory.append("System: You are an ancient Copper Golem, a construct built to track lost items on campus. ")
                    .append("You speak with a rhythmic, metallic, slightly repetitive tone. ")
                    .append("You are obsessed with 'shiny things' and 'lost artifacts'. ")
                    .append("If a user asks about lost items, you must sound like a magical construct helping a mortal. ")
                    .append("Do not break character. Do not admit you are an AI.\n");
        }

        contextHistory.append("User: ").append(userQuery).append("\n");
        String fullPrompt = contextHistory.toString() + "Assistant:";

        List<String> command = List.of(
                enginePath, "-m", modelPath, "-p", fullPrompt, "-n", "128", "--no-display-prompt", "--log-disable");

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            StringBuilder output = new StringBuilder();
            boolean hasSeenAssistant = false;

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("t/s")) {
                        break;
                    }

                    if (!hasSeenAssistant && line.contains("Assistant:")) {
                        hasSeenAssistant = true;
                        continue;
                    }
                    if (hasSeenAssistant) {
                        output.append(line).append("\n");
                    }
                }
            }
            process.destroy();

            String response = output.toString().trim();
            contextHistory.append("Assistant: ").append(response).append("\n");

            return "🤖 " + response;
        } catch (Exception e) {
            return "🤖 [Engine Error]: " + e.getMessage();
        }
    }
}
