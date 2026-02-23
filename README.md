# DSP Assignment - EMR MapReduce

## Author
- Username: leibk@post.bgu.ac.il
- Name: Shira Hadad
- ID: 214489833

## Project Overview
This project implements a two-step MapReduce pipeline executed on AWS EMR.
The goal is to process 1-gram and 2-gram datasets and compute LLR-based statistical association between word pairs across languages and decades.

The workflow includes:
- STEP\-A: Aggregation per word-pair, decade, and language
- STEP\-B: Final LLR computation and output generation

Both steps run sequentially on the same EMR cluster.

## Prerequisites
- Java and Maven installed.
- AWS credentials configured (permissions for S3 and EMR).
- S3 bucket accessible and configured in `cloud.aws.CloudConfig` (`JAR_S3_PATH`, etc.).

## Build \& Package
1. From the project root, build the shaded JAR:
    - `mvn clean package`
2. The JAR will be created under `target/` (e.g., `target/EMRCluster.jar`).

## Upload to S3
- Upload the built JAR to your S3 bucket and ensure `cloud.aws.CloudConfig.BUCKET` points to your bucket.

- Use the AWS CLI:
    - `aws s3 cp target/EMRCluster.jar s3://<your-bucket-name>/EMRCluster.jar`
    - Example:
      `aws s3 cp target/EMRCluster.jar s3://dsp-assignment2-bucket-shirahad/EMRCluster.jar`

- Note: There is already an updated JAR in the bucket `cloud.aws.CloudConfig.BUCKET`. You can run with that without rebuilding if no changes are needed.

## How to Run
- Run locally to submit the EMR job flow via `LocalApp`:
    - `java -cp target/<your-jar>.jar cloud.local.LocalApp <language> <combiner>`
- Args:
    - `<language>`: `EN` or `HE` - for datagram language
    - `<combiner>`: `true` or `false`- for using combiner or not
- Example:
    - `java -cp target/EMRCluster.jar cloud.local.LocalApp EN true`
- 
- Important: EMR jobs require the output S3 directory to not exist prior to
  execution. Please after each run delete the previous output and logs folders in S3 before triggering
  a new run, otherwise the cluster will terminate with
  FileAlreadyExistsException.

## EMR Steps
- STEP\-A:
    - Main class: `Hadoop.jobA.JobADriver`
    - Args: `language`, `combiner`
    - On failure: `TERMINATE_CLUSTER`
- STEP\-B:
    - Main class: `Hadoop.jobB.JobBDriver`
    - On failure: `TERMINATE_CLUSTER`

## Notes Regarding Implementation
1. English corpus modification (runtime constraint):
   The original assignment specifies: eng-us-all.
   Since this dataset is extremely large and AWS Academy sessions have strict time limits,
   the execution could not complete reliably within a single EMR session.

   ➡️ Therefore, for English processing, the project uses the British corpus: eng-gb-all.
2. English decades limited to 1980–2000 for the same reason
3. Combiner usage:
    - A combiner is implemented only for STEP A.
    - STEP B does not use a combiner.