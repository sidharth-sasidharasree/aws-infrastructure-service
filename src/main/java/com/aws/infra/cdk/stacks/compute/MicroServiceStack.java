package com.aws.infra.cdk.stacks.compute;

import com.aws.infra.cdk.models.compute.MicroServiceConfig;
import com.aws.infra.cdk.models.networking.VpcConfig;
import com.aws.infra.cdk.stacks.networking.NetworkStack;
import org.jetbrains.annotations.NotNull;
import software.amazon.awscdk.Fn;
import software.amazon.awscdk.RemovalPolicy;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.ec2.*;
import software.amazon.awscdk.services.ecr.IRepository;
import software.amazon.awscdk.services.ecr.Repository;
import software.amazon.awscdk.services.ecs.*;
import software.amazon.awscdk.services.ecs.patterns.ApplicationLoadBalancedFargateService;
import software.amazon.awscdk.services.elasticloadbalancingv2.*;
import software.amazon.awscdk.services.logs.LogGroup;
import software.amazon.awscdk.services.logs.RetentionDays;
import software.constructs.Construct;

import java.util.List;

public class MicroServiceStack extends Stack {

    public MicroServiceStack(final Construct scope, final String id, final StackProps props, List<MicroServiceConfig> microServiceConfigs, VpcConfig vpcConfig) {
        super(scope, id, props);

        // Lookup VPC
        IVpc vpc = vpcLookup(vpcConfig.getId());

        microServiceConfigs.forEach(s -> {

            // Reference ECS Cluster
            ICluster cluster = fetchCluster(vpc, s);

            // Create log Group
            LogGroup logGroup = configureLogGroup(s);

            // Create Task Definition
            FargateTaskDefinition taskDef = configureTaskDefinition(s, logGroup);

            // Create Fargate Service
            FargateService service = configureFargateService(vpcConfig, cluster, taskDef, vpc, s);

        });
    }

    private @NotNull LogGroup configureLogGroup(MicroServiceConfig s) {
        return LogGroup.Builder.create(this, s.getLogGroup().getName())
                .logGroupName(s.getLogGroup().getName())
                .retention(RetentionDays.valueOf(s.getLogGroup().getRetention()))
                .removalPolicy(RemovalPolicy.valueOf(s.getLogGroup().getRemovalPolicy()))
                .build();
    }

    private @NotNull FargateService configureFargateService(VpcConfig vpcConfig, ICluster cluster, FargateTaskDefinition taskDef, IVpc vpc, MicroServiceConfig service) {
        return FargateService.Builder.create(this, "MyFargateService")
                .cluster(cluster)
                .serviceName(service.getName())
                .taskDefinition(taskDef)
                .assignPublicIp(service.getAssignPublicIp())
                .desiredCount(service.getDesiredCount())
/*                .vpc(vpc)
                .taskSubnets(SubnetSelection.builder()
                        .subnets(subnetsLookup(vpcConfig))
                        .build())
                .securityGroups(null)*/
                .build();
    }

    private @NotNull ICluster fetchCluster(IVpc vpc, MicroServiceConfig msConfig) {
        return Cluster.fromClusterAttributes(this, "ImportedCluster", ClusterAttributes.builder()
                .clusterName(msConfig.getCluster())
                .vpc(vpc)
                .build());

    }

    private void exposeService(MicroServiceConfig s, ApplicationLoadBalancedFargateService service) {
        // Import alb
        IApplicationLoadBalancer alb = albLookup(s.getAlb());

        // Attach to existing ALB
        IApplicationListener listener = alb.getListeners().get(0); // assuming you have a listener
        listener.addTargets("AppTargets", AddApplicationTargetsProps.builder()
                .port(80)
                .targets(List.of(service.getService()))
                .build());
    }

    private @NotNull FargateTaskDefinition configureTaskDefinition(MicroServiceConfig msConfig, LogGroup logGroup) {

        IRepository repository = Repository.fromRepositoryName(this, "ImportedRepo", msConfig.getEcrRepo());

        // Task Definition
        FargateTaskDefinition taskDef = FargateTaskDefinition.Builder.create(this, "MyTaskDef")
                .family(msConfig.getName())
                .cpu(msConfig.getCpu())
                .memoryLimitMiB(msConfig.getMemory())
                .build();

        taskDef.addContainer("AppContainer", ContainerDefinitionOptions.builder()
                .containerName(msConfig.getName())
                .image(ContainerImage.fromEcrRepository(repository))
                .logging(AwsLogDriver.Builder.create()
                        .streamPrefix(msConfig.getName())
                        .logGroup(logGroup)
                        .build())
                .portMappings(List.of(PortMapping.builder().containerPort(80).build()))
                .readonlyRootFilesystem(Boolean.TRUE)
                .build());

        return taskDef;
    }

    public @NotNull IVpc vpcLookup(String vpcId) {
        return Vpc.fromLookup(this, "VpcLookupForAlb", VpcLookupOptions.builder().vpcId(vpcId).build());
    }

    public @NotNull IApplicationLoadBalancer albLookup(String albName) {
        String lbArn = Fn.importValue("ImportedAlb");
        return ApplicationLoadBalancer.fromApplicationLoadBalancerAttributes(
                this,
                "ImportedALB",
                ApplicationLoadBalancerAttributes.builder()
                        .loadBalancerArn(lbArn)
                        .build()
        );

    }

    private List<ISubnet> subnetsLookup(VpcConfig vpcConfig) {
        return NetworkStack.getSubnets(vpcConfig, SubnetType.PRIVATE_WITH_EGRESS.name()).stream().map(s -> Subnet.fromSubnetId(this, "Subnet-" + s, s)).toList();
    }
}
