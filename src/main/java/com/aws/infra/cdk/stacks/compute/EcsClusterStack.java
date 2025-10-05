package com.aws.infra.cdk.stacks.compute;

import com.aws.infra.cdk.models.compute.EcsClusterConfig;
import com.aws.infra.cdk.models.networking.VpcConfig;
import org.jetbrains.annotations.NotNull;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.ec2.IVpc;
import software.amazon.awscdk.services.ec2.Vpc;
import software.amazon.awscdk.services.ec2.VpcLookupOptions;
import software.amazon.awscdk.services.ecs.ContainerInsights;
import software.constructs.Construct;


import software.amazon.awscdk.services.ecs.Cluster;

public class EcsClusterStack extends Stack {

    public EcsClusterStack(final Construct scope, final String id, final StackProps props, EcsClusterConfig config, VpcConfig vpcConfig) {
        super(scope, id, props);

        Cluster cluster = Cluster.Builder.create(this, "FargateCluster")
                .vpc(vpcLookup(vpcConfig.getId()))
                .clusterName(config.getCluster().getName())
                .containerInsightsV2(ContainerInsights.valueOf(config.getCluster().getContainerInsights()))
                .build();

    }

    public @NotNull IVpc vpcLookup(String vpcId) {
        return Vpc.fromLookup(this, "VpcLookup", VpcLookupOptions.builder().vpcId(vpcId).build());
    }
}
