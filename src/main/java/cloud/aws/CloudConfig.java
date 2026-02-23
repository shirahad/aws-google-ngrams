package cloud.aws;

public final class CloudConfig {

    // =========================
    // AWS BASIC CONFIG
    // =========================

    public static final String REGION = "us-east-1";
    public static final String BUCKET = "dsp-assignment2-bucket-shirahad";

    // =========================
    // EMR CONFIG
    // =========================

    // EMR release label (includes Hadoop + LZO support)
    public static final String EMR_RELEASE_LABEL = "emr-6.15.0";

    // Instance types
    public static final String EMR_MASTER_INSTANCE_TYPE = "m4.large";
    public static final String EMR_WORKER_INSTANCE_TYPE = "m4.large";

    // Total number of instances (1 master + N workers)
    public static final int EMR_INSTANCE_COUNT = 7;

    // IAM roles for EMR (must already exist in AWS)
    public static final String EMR_JOB_FLOW_ROLE = "EMR_EC2_DefaultRole";
    public static final String EMR_SERVICE_ROLE = "EMR_DefaultRole";

    // =========================
    // JAR + INPUT / OUTPUT
    // =========================

    // Full S3 path to the application JAR
    public static String JAR_S3_PATH = "s3://" + BUCKET + "/EMRCluster.jar";

    // Input paths on S3
    public static String INPUT_PATH_2_EN = "s3://datasets.elasticmapreduce/ngrams/books/20090715/eng-us-all/2gram/data";
    public static String INPUT_PATH_2_HE = "s3://datasets.elasticmapreduce/ngrams/books/20090715/heb-all/2gram/data";
    public static String INPUT_PATH_1_EN = "s3://datasets.elasticmapreduce/ngrams/books/20090715/eng-us-all/1gram/data";
    public static String INPUT_PATH_1_HE = "s3://datasets.elasticmapreduce/ngrams/books/20090715/heb-all/1gram/data";

    // Input paths on S3 - subset for english
    public static String INPUT_PATH_2_EN_SUBSET = "s3://datasets.elasticmapreduce/ngrams/books/20090715/eng-gb-all/2gram/data";
    public static String INPUT_PATH_1_EN_SUBSET = "s3://datasets.elasticmapreduce/ngrams/books/20090715/eng-gb-all/1gram/data";

    // Test input paths on S3
    public static String TEST_INPUT_PATH_EN = "s3://" + BUCKET + "/input/eng/input_eng_ngrams.txt";
    public static String TEST_INPUT_PATH_HE = "s3://" + BUCKET + "/input/heb/input_heb_ngrams.txt";

    // Output paths on S3
    public static String OUTPUT_JOB_A = "s3://" + BUCKET + "/output/jobA";
    public static String OUTPUT_JOB_B = "s3://" + BUCKET + "/output/jobB";

    private CloudConfig() {
    }
}
