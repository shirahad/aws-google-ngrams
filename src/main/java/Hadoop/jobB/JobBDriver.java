package Hadoop.jobB;

import Hadoop.partitioner.LangDecadePartitioner;
import cloud.aws.CloudConfig;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat;

public class JobBDriver {

    public static void main(String[] args) throws Exception {

        // Input of Job B is the output of Job A
        Path jobAOutput = new Path(CloudConfig.OUTPUT_JOB_A);

        // Final output of the entire pipeline
        Path jobBOutput = new Path(CloudConfig.OUTPUT_JOB_B);

        Configuration conf = new Configuration();

        Job jobB = Job.getInstance(conf, "Step B - Compute LLR & Top-100");
        jobB.setJarByClass(JobBDriver.class);

        jobB.setMapperClass(JobB_Mapper.class);
        jobB.setReducerClass(JobB_Reducer.class);

        jobB.setPartitionerClass(LangDecadePartitioner.class);
        jobB.setSortComparatorClass(JobB_SortComparator.class);

        jobB.setInputFormatClass(TextInputFormat.class);
        jobB.setOutputFormatClass(TextOutputFormat.class);

        jobB.setOutputKeyClass(Text.class);
        jobB.setOutputValueClass(Text.class);

        // Input = output of Step A
        TextInputFormat.addInputPath(jobB, jobAOutput);

        // Final output
        TextOutputFormat.setOutputPath(jobB, jobBOutput);

        boolean success = jobB.waitForCompletion(true);
        System.exit(success ? 0 : 1);
    }
}
