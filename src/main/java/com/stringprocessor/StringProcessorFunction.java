package com.stringprocessor;

import com.aliyun.fc.runtime.StreamRequestHandler;
import com.aliyun.fc.runtime.Context;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class StringProcessorFunction implements StreamRequestHandler {

    @Override
    public void handleRequest(InputStream input, OutputStream output, Context context) throws IOException {

        String rawEvent;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            rawEvent = reader.lines().collect(Collectors.joining("\n"));
        }

        System.out.println("RAW EVENT: " + rawEvent);

        String requestBody;
        String format = "json";

        try {
            JsonObject event = JsonParser.parseString(rawEvent).getAsJsonObject();


            JsonObject queryParams = null;
            if (event.has("queryStringParameters") && !event.get("queryStringParameters").isJsonNull()) {
                queryParams = event.get("queryStringParameters").getAsJsonObject();
            } else if (event.has("queryParameters") && !event.get("queryParameters").isJsonNull()) {
                queryParams = event.get("queryParameters").getAsJsonObject();
            }

            if (queryParams != null && queryParams.has("format")) {
                format = queryParams.get("format").getAsString().toLowerCase();
                System.out.println("Detected format from query: " + format);
            } else {
                System.out.println("No format parameter found, using default json");
            }


            if (event.has("body")) {
                requestBody = event.get("body").getAsString();
                if (event.has("isBase64Encoded") && event.get("isBase64Encoded").getAsBoolean()) {
                    byte[] decoded = Base64.getDecoder().decode(requestBody);
                    requestBody = new String(decoded, StandardCharsets.UTF_8);
                }
            } else {
                requestBody = rawEvent;
            }
        } catch (Exception e) {
            writeError(output, "Failed to parse event: " + e.getMessage());
            return;
        }


        String inputString;
        try {
            JsonObject bodyJson = JsonParser.parseString(requestBody).getAsJsonObject();
            if (!bodyJson.has("input")) {
                writeError(output, "Missing 'input' field in JSON body");
                return;
            }
            inputString = bodyJson.get("input").getAsString();
        } catch (Exception e) {
            writeError(output, "Invalid request body: " + e.getMessage());
            return;
        }


        StringAnalysis sa = processString(inputString);


        String responseContent;
        if ("xml".equals(format)) {
            responseContent = sa.toXml();
            System.out.println("Returning XML response");
        } else {
            responseContent = sa.toJson();
            System.out.println("Returning JSON response");
        }
        output.write(responseContent.getBytes(StandardCharsets.UTF_8));
        output.flush();
    }


    private void writeError(OutputStream output, String msg) throws IOException {
        String errorJson = "{\"error\":\"" + escapeJson(msg) + "\"}";
        output.write(errorJson.getBytes(StandardCharsets.UTF_8));
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public StringAnalysis processString(String input) {
        StringAnalysis sa = new StringAnalysis();
        sa.originalInput = input;
        sa.characterCount = input.length();

        String[] words = input.trim().isEmpty() ? new String[0] : input.trim().split("\\s+");
        sa.wordCount = words.length;

        sa.stringReversed = new StringBuilder(input).reverse().toString();

        String[] revWords = Arrays.copyOf(words, words.length);
        Collections.reverse(Arrays.asList(revWords));
        sa.wordsReversed = String.join(" ", revWords);

        sa.uppercase = input.toUpperCase();
        sa.lowercase = input.toLowerCase();
        sa.crazyCase = toCrazyCase(input);
        sa.camelCase = toCamelCase(words);
        sa.kebabCase = Arrays.stream(words).map(String::toLowerCase).collect(Collectors.joining("-"));
        sa.snakeCase = Arrays.stream(words).map(String::toLowerCase).collect(Collectors.joining("_"));
        sa.vowelsRemoved = input.replaceAll("[aeiouAEIOU]", "");
        sa.charOccurrences = countCharacters(input);
        return sa;
    }

    public String toCrazyCase(String input) {
        StringBuilder sb = new StringBuilder(input.length());
        int alphaIndex = 0;
        for (char c : input.toCharArray()) {
            if (Character.isLetter(c)) {
                sb.append(alphaIndex % 2 == 0 ? Character.toLowerCase(c) : Character.toUpperCase(c));
                alphaIndex++;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public String toCamelCase(String[] words) {
        if (words.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String w = words[i].toLowerCase();
            if (i == 0) {
                sb.append(w);
            } else {
                sb.append(Character.toUpperCase(w.charAt(0)));
                sb.append(w.substring(1));
            }
        }
        return sb.toString();
    }

    public Map<String, Integer> countCharacters(String input) {
        Map<Character, Integer> raw = new LinkedHashMap<>();
        for (char c : input.toCharArray()) {
            raw.merge(c, 1, Integer::sum);
        }
        Map<String, Integer> result = new TreeMap<>();
        for (Map.Entry<Character, Integer> entry : raw.entrySet()) {
            result.put(String.valueOf(entry.getKey()), entry.getValue());
        }
        return result;
    }

    static class StringAnalysis {
        String originalInput;
        int characterCount;
        int wordCount;
        String stringReversed;
        String wordsReversed;
        String uppercase;
        String lowercase;
        String crazyCase;
        String camelCase;
        String kebabCase;
        String snakeCase;
        String vowelsRemoved;
        Map<String, Integer> charOccurrences;

        String toJson() {
            Gson pretty = new GsonBuilder().setPrettyPrinting().create();
            JsonObject obj = new JsonObject();
            obj.addProperty("originalInput", originalInput);
            obj.addProperty("characterCount", characterCount);
            obj.addProperty("wordCount", wordCount);
            obj.addProperty("stringReversed", stringReversed);
            obj.addProperty("wordsReversed", wordsReversed);
            obj.addProperty("uppercase", uppercase);
            obj.addProperty("lowercase", lowercase);
            obj.addProperty("crazyCase", crazyCase);
            obj.addProperty("camelCase", camelCase);
            obj.addProperty("kebabCase", kebabCase);
            obj.addProperty("snakeCase", snakeCase);
            obj.addProperty("vowelsRemoved", vowelsRemoved);
            obj.add("charOccurrences", pretty.toJsonTree(charOccurrences));
            return pretty.toJson(obj);
        }

        String toXml() {
            StringBuilder sb = new StringBuilder();
            sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            sb.append("<StringProcessorResult>\n");
            tag(sb, "originalInput", originalInput);
            tag(sb, "characterCount", String.valueOf(characterCount));
            tag(sb, "wordCount", String.valueOf(wordCount));
            tag(sb, "stringReversed", stringReversed);
            tag(sb, "wordsReversed", wordsReversed);
            tag(sb, "uppercase", uppercase);
            tag(sb, "lowercase", lowercase);
            tag(sb, "crazyCase", crazyCase);
            tag(sb, "camelCase", camelCase);
            tag(sb, "kebabCase", kebabCase);
            tag(sb, "snakeCase", snakeCase);
            tag(sb, "vowelsRemoved", vowelsRemoved);
            sb.append("  <charOccurrences>\n");
            for (Map.Entry<String, Integer> e : charOccurrences.entrySet()) {
                String key = e.getKey().equals(" ") ? "SPACE" : xmlEscape(e.getKey());
                sb.append("    <char key=\"").append(key).append("\">")
                        .append(e.getValue()).append("<char>\n");
            }
            sb.append("  <charOccurrences>\n");
            sb.append("<StringProcessorResult>");
            return sb.toString();
        }

        private void tag(StringBuilder sb, String name, String value) {
            sb.append("  <").append(name).append(">")
                    .append(xmlEscape(value))
                    .append("<").append(name).append(">\n");
        }

        private String xmlEscape(String s) {
            return s.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&apos;");
        }
    }
}