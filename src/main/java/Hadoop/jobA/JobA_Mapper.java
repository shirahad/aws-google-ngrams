package Hadoop.jobA;
import org.apache.hadoop.io.*;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.lib.input.FileSplit;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class JobA_Mapper extends Mapper<LongWritable, Text, Text, Text> {

    private final Set<String> stopWords = new HashSet<>();
    private String lang;
    private final Text outKey = new Text();
    private final Text outVal = new Text();

    @Override
    protected void setup(Context context) throws IOException {

        lang = context.getConfiguration().get("language");

        String fileName;

        if ("EN".equals(lang)) {
            fileName = "eng-stopwords.txt";
        } else {
            fileName = "heb-stopwords.txt";
        }

        InputStream in = getClass().getClassLoader().getResourceAsStream(fileName);

        if (in == null) {
            throw new RuntimeException("Stopwords file not found: " + fileName);
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String line;
        while ((line = br.readLine()) != null) {
            stopWords.add(line.trim().toLowerCase());
        }
        br.close();
    }

    @Override
    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        String line = value.toString().trim();
        if (line.isEmpty()) {
            return;
        }

        String[] parts = line.split("\t");
        if (parts.length < 4) return;

        // Validate token field (unigram or bigram, letters only)
        String tokenField = parts[0].trim(); // word OR "w1 w2"

        // Must contain at least one letter in any language (Hebrew / English)
        if (isInvalidWord(tokenField)) {
            return;
        }

        String[] tokens = tokenField.split(" ");
        // Allow only unigram or bigram
        if (tokens.length > 2) {
            return;
        }

        // Validate year
        if (!parts[1].matches("\\d{4}")) return;

        // Validate count
        if (!parts[2].matches("\\d+")) return;

        // Expected format:
        // token(s) \t year \t count \t volume

        int year = Integer.parseInt(parts[1]);
        long count = Long.parseLong(parts[2]);

        int decade = (year / 10) * 10;
        if ("EN".equals(lang)) {
            // For English, only consider decades 1800-2000
            if (decade < 1980 || decade > 2000) {
                return;
            }
        }
        String base = decade + "\t";


        // ------------------------
        // UNIGRAM CASE
        // ------------------------
        if (tokens.length == 1) {
            String w = tokens[0];
            // Skip stopwords
            if (stopWords.contains(w.toLowerCase())) {
                return;
            }

            // Emit (DECADE, W, *) -> count
            outKey.set(base + w + "\t*");
            outVal.set(Long.toString(count));
            context.write(outKey, outVal);

            // Emit (DECADE, *) -> count   for total corpus size (N)
            outKey.set(base + "*");
            outVal.set(Long.toString(count));
            context.write(outKey, outVal);
        }

        // ------------------------
        // BIGRAM CASE
        // ------------------------
        else if (tokens.length == 2) {
            String w1 = tokens[0];
            String w2 = tokens[1];
            if(isInvalidWord(w1) || isInvalidWord(w2)) {
                return; // Skip bigrams where either word lacks letters
            }
            // Skip stopwords
            if (stopWords.contains(w1.toLowerCase()) || stopWords.contains(w2.toLowerCase())) {
                return;
            }

            String pair = w1 + "#" + w2 + ":" + count;

            // Emit (DECADE, W1) -> (W1#W2:count)
            outKey.set(base + w1);
            outVal.set(pair);
            context.write(outKey, outVal);

            // Emit (DECADE, W2) -> (W1#W2:count)
            outKey.set(base + w2);
            outVal.set(pair);
            context.write(outKey, outVal);
        }

    }

    private boolean isInvalidWord(String w) {
        // At least one Unicode letter (Hebrew, English, etc.)
        return w == null || !w.matches(".*\\p{L}.*");
    }

}

