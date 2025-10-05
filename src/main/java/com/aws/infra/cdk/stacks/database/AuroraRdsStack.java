package com.aws.infra.cdk.stacks.database;

import com.aws.infra.cdk.models.networking.VpcConfig;
import com.aws.infra.cdk.models.database.AuroraRdsConfig;
import com.aws.infra.cdk.stacks.networking.NetworkStack;
import org.jetbrains.annotations.NotNull;
import software.amazon.awscdk.SecretValue;
import software.amazon.awscdk.services.ec2.*;
import java.util.stream.IntStream;
import software.amazon.awscdk.services.rds.*;
import software.constructs.Construct;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;

import java.util.List;

public class AuroraRdsStack extends Stack {

    public AuroraRdsStack(final Construct scope, final String id, final StackProps props, final VpcConfig vpcConfig, final AuroraRdsConfig config) {
        super(scope, id, props);

        DatabaseCluster cluster = DatabaseCluster.Builder.create(this, "AuroraCluster")
                .engine(DatabaseClusterEngine.auroraPostgres(AuroraPostgresClusterEngineProps.builder().version(AuroraPostgresEngineVersion.VER_16_8).build()))
                .credentials(Credentials.fromPassword(config.getUsername(), SecretValue.unsafePlainText(config.getPassword())))
                .writer(ClusterInstance.serverlessV2("WriterInstance"))
                .readers(IntStream.range(0, config.getInstances().getReaders().size())
                        .mapToObj(i -> ClusterInstance.serverlessV2("ReaderInstance" + i))
                        .toList())
                .vpc(vpcLookup(vpcConfig.getId()))
                .vpcSubnets(
                        SubnetSelection.builder()
                                .subnets(subnetsLookup(vpcConfig))
                                .build())
                .subnetGroup(dbSubnetGroupLookup(vpcConfig.getDbSubnetGroup().getName()))
                .enableDataApi(config.getDataApi())
                .deletionProtection(config.getDeletionProtection())
                .enablePerformanceInsights(config.getPerformanceInsights())
                .storageEncrypted(config.getEncrypted())
                .build();

    }

    private List<ISubnet> subnetsLookup(VpcConfig vpcConfig) {
        return NetworkStack.getSubnets(vpcConfig, SubnetType.PRIVATE_WITH_EGRESS.name()).stream().map(s -> Subnet.fromSubnetId(this, "Subnet-" + s, s)).toList();
    }

    public @NotNull IVpc vpcLookup(String vpcId) {
        return Vpc.fromLookup(this, "VpcLookup", VpcLookupOptions.builder().vpcId(vpcId).build());
    }

    private @NotNull ISubnetGroup dbSubnetGroupLookup(String dbSubnetGroupName) {
        return SubnetGroup.fromSubnetGroupName(this, "SubnetGroupLookup", dbSubnetGroupName);
    }
}
