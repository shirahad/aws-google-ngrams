package Hadoop.jobA;
import org.apache.hadoop.io.*;
import org.apache.hadoop.mapreduce.Reducer;

import java.io.IOException;

public class JobA_Reducer extends Reducer<Text, Text, Text, Text> {

    private long currentUnigramCount = -1;

    private final Text outKey = new Text();
    private final Text outVal = new Text();

    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context)
            throws IOException, InterruptedException {

        String keyStr = key.toString();
        String[] parts = keyStr.split("\t");

        // -----------------------------
        // CASE 1: (DECADE, *)
        // -----------------------------
        if (parts.length == 2 && parts[1].equals("*")) {

            long sum = 0;
            for (Text v : values) {
                String val = v.toString();
                if (!val.matches("\\d+")) continue;
                sum += Long.parseLong(val);
            }

            outVal.set(Long.toString(sum));
            context.write(key, outVal);
            return;
        }

        // -----------------------------
        // CASE 2: (DECADE, W, *)
        // -----------------------------
        if (parts.length == 3 && parts[2].equals("*")) {

            long sum = 0;
            for (Text v : values) {
                String val = v.toString();
                if (!val.matches("\\d+")) continue;
                sum += Long.parseLong(val);
            }

            // Store unigram count for the next reduce call
            currentUnigramCount = sum;
            return;
        }

        // -----------------------------
        // CASE 3: (DECADE, W)
        // -----------------------------
        String currentWord = parts[1];

        for (Text v : values) {

            String val = v.toString();

            // Expected format: W1#W2:COUNT
            if (!val.contains("#")) continue;

            String[] pairParts = val.split(":");
            String pair = pairParts[0];
            String pairCount = pairParts[1];

            String[] words = pair.split("#");
            String w1 = words[0];

            // Emit (DECADE, W1#W2) -> c1
            outKey.set(parts[0] + "\t" + pair);
            outVal.set("U:" + currentWord + ":" + currentUnigramCount);
            context.write(outKey, outVal);

            // Emit only if this reducer is responsible for the first word
            if (currentWord.equals(w1)) {

                // Emit (DECADE, W1#W2) -> c12
                outKey.set(parts[0] + "\t" + pair);
                outVal.set("P:" + pairCount);
                context.write(outKey, outVal);
            }
        }
    }
}

