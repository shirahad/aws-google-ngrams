package Hadoop.jobA;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

import java.io.IOException;

public class JobA_Combiner extends Reducer<Text, Text, Text, Text> {

    private final Text outVal = new Text();

    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context)
            throws IOException, InterruptedException {

        String keyStr = key.toString();
        String[] parts = keyStr.split("\t");

        // ONLY CASE: (DECADE, *)
        if (parts.length == 2 && parts[1].equals("*")) {
            long sum = 0;
            for (Text v : values) {
                sum += Long.parseLong(v.toString());
            }

            outVal.set(Long.toString(sum));
            context.write(key, outVal);
            return;
        }

        // All other keys → pass values unchanged
        for (Text v : values) {
            context.write(key, v);
        }
    }
}
