package cloud.local;

import cloud.aws.CloudConfig;
import cloud.aws.EMRHelper;
import software.amazon.awssdk.services.emr.model.HadoopJarStepConfig;
import software.amazon.awssdk.services.emr.model.StepConfig;

import java.util.ArrayList;
import java.util.List;

public class LocalApp {

    public static void main(String[] args) {

        // =========================
        // STEP A CONFIG
        // =========================
        if (args.length != 2){
            System.err.println("Usage: <language:HE|EN> <combiner:true|false>");
            System.exit(1);
        }
        String language = args[0].toUpperCase();
        String combiner = args[1].toLowerCase();
        if (!language.equals("EN") && !language.equals("HE")) {
            System.err.println("Language must be 'EN' or 'HE'");
            System.exit(1);
        }

        if (!combiner.equals("true") && !combiner.equals("false")) {
            System.err.println("Combiner must be 'true' or 'false'");
            System.exit(1);
        }

        HadoopJarStepConfig stepAJar = HadoopJarStepConfig.builder()
                .jar(CloudConfig.JAR_S3_PATH)
                .mainClass("Hadoop.jobA.JobADriver")
                .args(language, combiner)
                .build();

        StepConfig stepA = StepConfig.builder()
                .name("STEP-A")
                .hadoopJarStep(stepAJar)
                .actionOnFailure("TERMINATE_CLUSTER")
                .build();

        // =========================
        // STEP B CONFIG
        // =========================
        HadoopJarStepConfig stepBJar = HadoopJarStepConfig.builder()
                .jar(CloudConfig.JAR_S3_PATH)
                .mainClass("Hadoop.jobB.JobBDriver")
                .build();

        StepConfig stepB = StepConfig.builder()
                .name("STEP-B")
                .hadoopJarStep(stepBJar)
                .actionOnFailure("TERMINATE_CLUSTER")
                .build();

        // =========================
        // SUBMIT JOB FLOW
        // =========================
        List<StepConfig> steps = new ArrayList<>();
        steps.add(stepA);
        steps.add(stepB);
        EMRHelper.getInstance().runJobFlow("DSP-ASSIGNMENT-STEP-A-B", steps);
    }
}
