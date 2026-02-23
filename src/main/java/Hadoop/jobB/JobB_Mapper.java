package Hadoop.jobB;
import org.apache.hadoop.io.*;
import org.apache.hadoop.mapreduce.Mapper;

import java.io.IOException;

public class JobB_Mapper extends Mapper<LongWritable, Text, Text, Text> {

    @Override
    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        String line = value.toString();

        int lastTab = line.lastIndexOf('\t');
        if (lastTab == -1) return; // safety

        String realKey = line.substring(0, lastTab);
        String realVal = line.substring(lastTab + 1);

        context.write(new Text(realKey), new Text(realVal));
    }

}

