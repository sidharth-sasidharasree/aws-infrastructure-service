package com.aws.infra.cdk.stacks.security;

import com.aws.infra.cdk.models.security.CertificateConfig;
import software.amazon.awscdk.CfnOutput;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.certificatemanager.Certificate;
import software.amazon.awscdk.services.certificatemanager.CertificateValidation;
import software.amazon.awscdk.services.route53.HostedZone;
import software.amazon.awscdk.services.route53.HostedZoneProviderProps;
import software.amazon.awscdk.services.route53.IHostedZone;
import software.constructs.Construct;

public class CertificateStack extends Stack {

    private final String certificateArn;

    public CertificateStack(final Construct scope, final String id, final StackProps props, CertificateConfig config) {
        super(scope, id, props);

        IHostedZone hostedZone = HostedZone.fromLookup(this, "HostedZone", HostedZoneProviderProps.builder()
                .domainName(config.getHostedZoneDomain())
                .build());

        Certificate certificate = Certificate.Builder.create(this, "MyCertificate")
                .domainName(config.getDomainName())
                .validation(CertificateValidation.fromDns(hostedZone))
                .build();

        this.certificateArn = certificate.getCertificateArn();

        CfnOutput.Builder.create(this, "CertificateArn")
                .value(this.certificateArn)
                .exportName(config.getName())
                .build();

    }
}
