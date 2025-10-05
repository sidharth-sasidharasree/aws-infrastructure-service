package com.aws.infra.cdk.stacks.storage;

import com.aws.infra.cdk.models.storage.S3Config;
import software.amazon.awscdk.RemovalPolicy;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.s3.BlockPublicAccess;
import software.amazon.awscdk.services.s3.Bucket;
import software.amazon.awscdk.services.s3.BucketEncryption;
import software.amazon.awscdk.services.s3.deployment.BucketDeployment;
import software.amazon.awscdk.services.s3.deployment.Source;
import software.constructs.Construct;

import java.util.List;

public class S3Stack extends Stack {

    public S3Stack(final Construct scope, final String id, final StackProps props, List<S3Config> config) {
        super(scope, id, props);

        config.forEach(b -> {

            // Create S3 bucket
            Bucket bucket = Bucket.Builder.create(this, b.getName())
                    .bucketName(b.getName())
                    .versioned(b.isVersioned())
                    .encryption(BucketEncryption.valueOf(b.getEncryption()))
                    .removalPolicy(RemovalPolicy.valueOf(b.getRemovalPolicy()))
                    .blockPublicAccess(BlockPublicAccess.BLOCK_ALL)
                    .autoDeleteObjects(b.isAutoDelete())
                    .build();

            // Deploy static content to the bucket
            BucketDeployment.Builder.create(this, "DeployStaticContent")
                    .sources(List.of(Source.asset("src/main/resources/static")))
                    .destinationBucket(bucket)
                    .build();

        });
    }

}
