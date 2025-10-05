package com.aws.infra.cdk.stacks.networking;


import com.aws.infra.cdk.config.EnvironmentConfig;
import com.aws.infra.cdk.models.networking.Route53Config;
import com.aws.infra.cdk.models.networking.VpcConfig;

import org.jetbrains.annotations.NotNull;
import software.amazon.awscdk.RemovalPolicy;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.ec2.SubnetType;
import software.amazon.awscdk.services.route53.PublicHostedZone;
import software.constructs.Construct;

import software.amazon.awscdk.services.rds.CfnDBSubnetGroup;

import java.util.List;


public class NetworkStack extends Stack {
 
    public NetworkStack(final Construct scope, final String id, final StackProps props, EnvironmentConfig.NetworkingConfig config) {
        super(scope, id, props);
        createDbSubnetGroup(config.getVpc());
        createHostedZone(config.getRoute53());
    }

    private void createHostedZone(Route53Config routeConfig) {
        PublicHostedZone hostedZone = PublicHostedZone.Builder.create(this, "HostedZone")
                .zoneName(routeConfig.getName())
                .comment(routeConfig.getDescription())
                .build();

        hostedZone.applyRemovalPolicy(RemovalPolicy.valueOf(routeConfig.getRemovalPolicy()));
    }

    private void createDbSubnetGroup(VpcConfig vpcConfig) {
        CfnDBSubnetGroup dbSubnetGroup = CfnDBSubnetGroup.Builder.create(this, vpcConfig.getDbSubnetGroup().getName())
                .dbSubnetGroupDescription(vpcConfig.getDbSubnetGroup().getDescription())
                .subnetIds(getSubnets(vpcConfig, SubnetType.PRIVATE_WITH_EGRESS.name()))
                .dbSubnetGroupName(vpcConfig.getDbSubnetGroup().getName())
                .build();
    }

    public static @NotNull List<String> getSubnets(VpcConfig config, String subnetType) {
        return config.getSubnets().stream().filter(s -> s.getType().equals(subnetType)).map(VpcConfig.SubnetConfig::getId).toList();
    }
}
 
