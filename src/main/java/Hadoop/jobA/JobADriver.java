package Hadoop.jobA;

import Hadoop.partitioner.LangDecadePartitioner;
import cloud.aws.CloudConfig;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.SequenceFileInputFormat;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat;

import java.util.Objects;

public class JobADriver {

    public static void main(String[] args) throws Exception {

        String language = args[0];
        boolean combiner = Objects.equals(args[1], "true");

        Configuration conf = new Configuration();
        conf.set("language", language);

        // LZO compression support
        conf.set("io.compression.codecs", "com.hadoop.compression.lzo.LzoCodec");

        Job jobA = Job.getInstance(conf, "Step A - Prepare Counts");
        jobA.setJarByClass(JobADriver.class);

        jobA.setMapperClass(JobA_Mapper.class);
        jobA.setReducerClass(JobA_Reducer.class);
        if (combiner) {
            jobA.setCombinerClass(JobA_Combiner.class);
        }
        jobA.setPartitionerClass(LangDecadePartitioner.class);
        jobA.setSortComparatorClass(JobA_SortComparator.class);

        // Input = Sequence Files
        jobA.setInputFormatClass(SequenceFileInputFormat.class);
//        jobA.setInputFormatClass(TextInputFormat.class);
        jobA.setOutputFormatClass(TextOutputFormat.class);

        jobA.setOutputKeyClass(Text.class);
        jobA.setOutputValueClass(Text.class);

        // =========================
        // MULTIPLE INPUT PATHS
        // =========================

        if (language.equals("EN")) {
            // English 1-gram + 2-gram
            SequenceFileInputFormat.addInputPath(jobA,
                    new Path(CloudConfig.INPUT_PATH_1_EN_SUBSET));
            SequenceFileInputFormat.addInputPath(jobA,
                    new Path(CloudConfig.INPUT_PATH_2_EN_SUBSET));
        } else if (language.equals("HE")) {
            // Hebrew 1-gram + 2-gram
            SequenceFileInputFormat.addInputPath(jobA,
                    new Path(CloudConfig.INPUT_PATH_1_HE));
            SequenceFileInputFormat.addInputPath(jobA,
                    new Path(CloudConfig.INPUT_PATH_2_HE));
        } else {
            System.err.println("Language must be 'EN' or 'HE'");
            System.exit(1);
        }
        //test
//        if (language.equals("EN")) {
//            TextInputFormat.addInputPath(jobA,
//                    new Path(CloudConfig.TEST_INPUT_PATH_EN ));
//        } else if (language.equals("HE")) {
//            TextInputFormat.addInputPath(jobA,
//                    new Path(CloudConfig.TEST_INPUT_PATH_HE ));
//        } else {
//            System.err.println("Language must be 'EN' or 'HE'");
//            System.exit(1);
//        }

        // Output
        TextOutputFormat.setOutputPath(jobA, new Path(CloudConfig.OUTPUT_JOB_A));

        boolean success = jobA.waitForCompletion(true);
        System.exit(success ? 0 : 1);
    }
}
