package com.aws.infra.cdk.stacks.networking;

import com.aws.infra.cdk.models.networking.AlbConfig;
import com.aws.infra.cdk.models.networking.VpcConfig;
import org.jetbrains.annotations.NotNull;
import software.amazon.awscdk.CfnOutput;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.certificatemanager.Certificate;
import software.amazon.awscdk.services.certificatemanager.CertificateValidation;
import software.amazon.awscdk.services.certificatemanager.ICertificate;
import software.amazon.awscdk.services.ec2.*;
import software.amazon.awscdk.services.elasticloadbalancingv2.*;
import software.amazon.awscdk.services.route53.*;
import software.amazon.awscdk.services.route53.targets.LoadBalancerTarget;
import software.constructs.Construct;

import java.util.List;

public class AlbStack extends Stack {

    private final String albArn;

    public AlbStack(final Construct scope, final String id, final StackProps props, VpcConfig vpcConfig, AlbConfig config) {

        super(scope, id, props);

        // Lookup VPC
        IVpc vpc = vpcLookup(vpcConfig.getId());

        // Lookup Hosted zone
        IHostedZone hostedZone = HostedZone.fromLookup(this, "HostedZone", HostedZoneProviderProps.builder()
                .domainName(config.getDomainName())
                .build());

        // Reference an existing ACM certificate
        ICertificate certificate = Certificate.Builder.create(this, "MyCertificate")
                .domainName(config.getDomainName())
                .certificateName(config.getCertificate().getName())
                .validation(CertificateValidation.fromDns(hostedZone))
                .build();

        // Create Application Load Balancer
        ApplicationLoadBalancer alb = createAlb(vpc, vpcConfig, config);

        // Create Application Listener
        ApplicationListener commonListener = createListener(alb, certificate, config.getListener());

        // Create Target Groups
        configureTargetGroups(config, vpc, commonListener);

        // Add Hosted zone records
        addHostedZoneRecords(config, hostedZone, alb);

        this.albArn = alb.getLoadBalancerArn();

        exportAlbConfig(config);
    }

    private void addHostedZoneRecords(AlbConfig config, IHostedZone hostedZone, ApplicationLoadBalancer alb) {
        ARecord.Builder.create(this, "AliasRecord")
                .zone(hostedZone)
                .recordName(config.getRecord())
                .target(RecordTarget.fromAlias(new LoadBalancerTarget(alb)))
                .build();
    }

    private void configureTargetGroups(AlbConfig config, IVpc vpc, ApplicationListener commonListener) {
        config.getTargetGroups().forEach(tg -> {
            ApplicationTargetGroup targetGroup = ApplicationTargetGroup.Builder.create(this, "MyTargetGroup")
                    .vpc(vpc)
                    .protocol(ApplicationProtocol.valueOf(tg.getProtocol()))
                    .targetType(TargetType.valueOf(tg.getType()))
                    .port(tg.getPort())
                    .build();


            ApplicationListenerRule rule = ApplicationListenerRule.Builder.create(this, "PathBasedRule")
                    .listener(commonListener)
                    .priority(tg.getPriority())
                    .conditions(List.of(ListenerCondition.pathPatterns(List.of(tg.getListenerPath()))))
                    .targetGroups(List.of(targetGroup))
                    .build();
        });
    }

    private static @NotNull ApplicationListener createListener(@NotNull ApplicationLoadBalancer alb, ICertificate certificate, AlbConfig.@NotNull Listener listener) {
        return alb.addListener("Listener", BaseApplicationListenerProps.builder()
                .port(listener.getPort())
                .open(true)
                .certificates(List.of(ListenerCertificate.fromCertificateManager(certificate)))
                .defaultAction(ListenerAction.fixedResponse(listener.getFixedResponse(), FixedResponseOptions.builder()
                        .contentType(listener.getContentType())
                        .messageBody(listener.getMessageBody())
                        .build()))
                .build());
    }

    private @NotNull ApplicationLoadBalancer createAlb(IVpc vpc, VpcConfig vpcConfig, @NotNull AlbConfig config) {
        return ApplicationLoadBalancer.Builder.create(this, "MyALB")
                .loadBalancerName(config.getName())
                .vpc(vpc)
                .vpcSubnets(SubnetSelection.builder()
                        .subnets(subnetsLookup(vpcConfig))
                        .build())
                .internetFacing(true)
                .build();
    }

    private void exportAlbConfig(@NotNull AlbConfig config) {
        CfnOutput.Builder.create(this, "LoadBalancerArn")
                .value(this.albArn)
                .exportName(config.getName())
                .build();
    }

    public @NotNull IVpc vpcLookup(String vpcId) {
        return Vpc.fromLookup(this, "VpcLookupForAlb", VpcLookupOptions.builder().vpcId(vpcId).build());
    }

    private List<ISubnet> subnetsLookup(VpcConfig vpcConfig) {
        return NetworkStack.getSubnets(vpcConfig, SubnetType.PUBLIC.name()).stream().map(s -> Subnet.fromSubnetId(this, "Subnet-" + s, s)).toList();
    }

}
