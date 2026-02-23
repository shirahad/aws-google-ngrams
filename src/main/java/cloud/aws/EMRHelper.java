package cloud.aws;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.emr.EmrClient;
import software.amazon.awssdk.services.emr.model.*;

import java.util.ArrayList;
import java.util.List;

public class EMRHelper {

    private static final EMRHelper INSTANCE = new EMRHelper();
    private final EmrClient emr;

    private EMRHelper() {
        this.emr = EmrClient.builder()
                .region(Region.of(CloudConfig.REGION))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }

    public static EMRHelper getInstance() {
        return INSTANCE;
    }

    // =========================================================
    // Cluster Creation
    // =========================================================

    public String runJobFlow(
            String clusterName,
            List<StepConfig> steps
    ) {

        JobFlowInstancesConfig instances = JobFlowInstancesConfig.builder()
                .instanceCount(CloudConfig.EMR_INSTANCE_COUNT)
                .masterInstanceType(CloudConfig.EMR_MASTER_INSTANCE_TYPE)
                .slaveInstanceType(CloudConfig.EMR_WORKER_INSTANCE_TYPE)
                .keepJobFlowAliveWhenNoSteps(false)
                .build();

        RunJobFlowRequest request = RunJobFlowRequest.builder()
                .name(clusterName)
                .releaseLabel(CloudConfig.EMR_RELEASE_LABEL)
                .instances(instances)
                .steps(steps)
                .serviceRole(CloudConfig.EMR_SERVICE_ROLE)
                .jobFlowRole(CloudConfig.EMR_JOB_FLOW_ROLE)
                .logUri("s3://" + CloudConfig.BUCKET + "/logs/")
                .build();

        RunJobFlowResponse response = emr.runJobFlow(request);

        String clusterId = response.jobFlowId();
        System.out.println("EMR Cluster started: " + clusterId);

        return clusterId;
    }

    // =========================================================
    // Step Builder (Generic)
    // =========================================================

    public StepConfig buildStep(
            String stepName,
            String jarS3Path,
            String mainClass,
            List<String> args
    ) {

        HadoopJarStepConfig jarStep = HadoopJarStepConfig.builder()
                .jar(jarS3Path)
                .mainClass(mainClass)
                .args(args)
                .build();

        return StepConfig.builder()
                .name(stepName)
                .actionOnFailure(ActionOnFailure.TERMINATE_CLUSTER)
                .hadoopJarStep(jarStep)
                .build();
    }

    // =========================================================
    // Cluster Monitoring
    // =========================================================

    public DescribeClusterResponse describeCluster(String clusterId) {
        return emr.describeCluster(
                DescribeClusterRequest.builder()
                        .clusterId(clusterId)
                        .build()
        );
    }

    public List<StepSummary> listSteps(String clusterId) {
        return emr.listSteps(
                ListStepsRequest.builder()
                        .clusterId(clusterId)
                        .build()
        ).steps();
    }

    public void terminateCluster(String clusterId) {
        emr.terminateJobFlows(
                TerminateJobFlowsRequest.builder()
                        .jobFlowIds(clusterId)
                        .build()
        );
        System.out.println("Cluster terminated: " + clusterId);
    }

    // =========================================================
    // Utility
    // =========================================================

    public List<StepConfig> createEmptyStepList() {
        return new ArrayList<>();
    }
}
