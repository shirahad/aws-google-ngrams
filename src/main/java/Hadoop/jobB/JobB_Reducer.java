package Hadoop.jobB;
import utils.LogLikelihood;
import org.apache.hadoop.io.*;
import org.apache.hadoop.mapreduce.Reducer;

import java.io.IOException;
import java.util.PriorityQueue;

public class JobB_Reducer extends Reducer<Text, Text, Text, Text> {

    private long N = -1;

    // Min-heap for top-100
    private PriorityQueue<Pair> top100;

    @Override
    protected void setup(Context context) {
        top100 = new PriorityQueue<>();
    }

    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context) {

        String keyStr = key.toString();

        String[] parts = keyStr.split("\t");

        // Key format: decade\t token
        String decade = parts[0];
        String token = parts[1]; // "*" OR "w1#w2"

        // -----------------------------
        // CASE 1: Global corpus size
        // -----------------------------
        if (token.equals("*")) {

            for (Text v : values) {
                String val = v.toString();
                if (!val.matches("\\d+")) continue;
                N = Long.parseLong(val);
            }
            return;
        }

        // -----------------------------
        // CASE 2: Bigram
        // -----------------------------
        long c12 = -1;
        long c1 = -1;
        long c2 = -1;
        String w1 = token.split("#")[0];
        String w2 = token.split("#")[1];

        for (Text v : values) {

            String val = v.toString();
            // Bigram count
            if (val.startsWith("P:")) {
                // Format: P:count
                String sub = val.substring(2);
                if (!sub.matches("\\d+")) continue;
                c12 = Long.parseLong(sub);
                continue;
            }

            // Unigram count
            if (val.startsWith("U:")) {
                // Format: U:word:count
                String[] uParts = val.split(":");
                if (!uParts[2].matches("\\d+")) continue;
                long count = Long.parseLong(uParts[2]);

                if (uParts[1].equals(w1)) {
                    c1 = count;
                } else if (uParts[1].equals(w2)) {
                    c2 = count;
                }
            }
        }

        // Safety check
        if (c12 <= 0 || c1 <= 0 || c2 <= 0 || N <= 0) {
            return;
        }

        // -----------------------------
        // LLR Computation
        // -----------------------------
        double llr = LogLikelihood.computeLLR(c1, c2, c12, N);

        // -----------------------------
        // Maintain Top-100
        // -----------------------------
        String pair = token;

        top100.offer(new Pair(decade, pair, llr));
        if (top100.size() > 100) {
            top100.poll(); // Remove smallest
        }
    }

    @Override
    protected void cleanup(Context context)
            throws IOException, InterruptedException {

        // Emit final Top-100 list
        while (!top100.isEmpty()) {
            Pair p = top100.poll();
            String outKey = p.decade + "\t" + p.pair;

            context.write(
                    new Text(outKey),
                    new Text(Double.toString(p.llr))
            );

        }
    }

    // -----------------------------
    // Internal Pair class
    // -----------------------------
    static class Pair implements Comparable<Pair> {
        String decade;
        String pair;
        double llr;

        Pair(String decade, String p, double l) {
            this.decade = decade;
            pair = p;
            llr = l;
        }

        @Override
        public int compareTo(Pair o) {
            return Double.compare(this.llr, o.llr);
        }
    }
}
