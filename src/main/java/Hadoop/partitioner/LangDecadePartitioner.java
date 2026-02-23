package Hadoop.partitioner;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Partitioner;

public class LangDecadePartitioner extends Partitioner<Text, Text> {

    @Override
    public int getPartition(Text key, Text value, int numReducers) {

        // Key formats supported:
        // DECADE\t*
        // DECADE\tW
        // DECADE\tW\t*
        // DECADE\tW1#W2

        String[] parts = key.toString().split("\t");

        String decade = parts[0];

        return Math.abs(decade.hashCode()) % numReducers;
    }
}

