package com.aws.infra.cdk.stacks.ui;

import com.aws.infra.cdk.models.ui.UIConfig;
import software.amazon.awscdk.*;
import software.amazon.awscdk.services.certificatemanager.Certificate;
import software.amazon.awscdk.services.certificatemanager.CertificateValidation;
import software.amazon.awscdk.services.cloudfront.*;
import software.amazon.awscdk.services.cloudfront.origins.S3BucketOrigin;
import software.amazon.awscdk.services.route53.*;
import software.amazon.awscdk.services.route53.targets.*;
import software.amazon.awscdk.services.s3.BlockPublicAccess;
import software.amazon.awscdk.services.s3.Bucket;
import software.amazon.awscdk.services.s3.BucketEncryption;
import software.amazon.awscdk.services.s3.deployment.BucketDeployment;
import software.amazon.awscdk.services.s3.deployment.Source;
import software.amazon.awscdk.services.wafv2.CfnWebACL;
import software.constructs.Construct;

import java.util.List;

public class UIHostingStack extends Stack {

    public UIHostingStack(final Construct scope, final String id, final StackProps props, UIConfig config) {
        super(scope, id, props);

        // Create a WAF Web ACL
        CfnWebACL webAcl = CfnWebACL.Builder.create(this, "MyWebACL")
                .defaultAction(CfnWebACL.DefaultActionProperty.builder()
                        .allow(CfnWebACL.AllowActionProperty.builder().build())
                        .build())
                .scope(config.getWebAcl().getScope())
                .visibilityConfig(CfnWebACL.VisibilityConfigProperty.builder()
                        .sampledRequestsEnabled(config.getWebAcl().getSampledRequestsEnabled())
                        .cloudWatchMetricsEnabled(config.getWebAcl().getSampledRequestsEnabled())
                        .metricName(config.getWebAcl().getMetricName())
                        .build())
                .name(config.getWebAcl().getName())
                .description(config.getWebAcl().getDescription())
                .build();

        config.getCloudfront().forEach(c -> {

            // Create S3 bucket
            Bucket bucket = Bucket.Builder.create(this, c.getS3Bucket().getName())
                    .bucketName(c.getS3Bucket().getName())
                    .versioned(c.getS3Bucket().isVersioned())
                    .encryption(BucketEncryption.valueOf(c.getS3Bucket().getEncryption()))
                    .removalPolicy(RemovalPolicy.valueOf(c.getS3Bucket().getRemovalPolicy()))
                    .blockPublicAccess(BlockPublicAccess.BLOCK_ALL)
                    .autoDeleteObjects(c.getS3Bucket().isAutoDelete())
                    .build();

            // Deploy static content to the bucket
            BucketDeployment.Builder.create(this, "DeployStaticContent")
                    .sources(List.of(Source.asset("src/main/resources/static")))
                    .destinationBucket(bucket)
                    .build();

            // Lookup hosted zone
            IHostedZone hostedZone = HostedZone.fromLookup(this, "HostedZone", HostedZoneProviderProps.builder()
                    .domainName(c.getHostedDomain())
                    .build());

            // Origin Access Identity
            OriginAccessIdentity oai = OriginAccessIdentity.Builder.create(this, "OAI")
                    .comment(c.getDomainName())
                    .build();

            // Create certificate
            Certificate certificate = Certificate.Builder.create(this, "MyCertificate")
                    .domainName(c.getCertificate().getDomainName())
                    .certificateName(c.getCertificate().getName())
                    .validation(CertificateValidation.fromDns(hostedZone))
                    .build();

            // CloudFront Distribution
            Distribution distribution = Distribution.Builder.create(this, "UIDistribution")
                    .defaultRootObject("index.html")
                    .enabled(true)
                    .priceClass(PriceClass.PRICE_CLASS_100)
                    .httpVersion(HttpVersion.HTTP2)
                    .domainNames(List.of(c.getDomainName()))
                    .certificate(certificate)
                    .enableLogging(true)
                    .errorResponses(List.of(
                            ErrorResponse.builder()
                                    .httpStatus(404)
                                    .responseHttpStatus(404)
                                    .responsePagePath("/error.html")
                                    .ttl(Duration.seconds(300))
                                    .build(),
                            ErrorResponse.builder()
                                    .httpStatus(403)
                                    .responseHttpStatus(403)
                                    .responsePagePath("/error.html")
                                    .ttl(Duration.seconds(300))
                                    .build()
                    ))
                    .defaultBehavior(BehaviorOptions.builder()
                            .origin(S3BucketOrigin.withOriginAccessControl(bucket))
                            .allowedMethods(AllowedMethods.ALLOW_ALL)
                            .viewerProtocolPolicy(ViewerProtocolPolicy.valueOf(c.getViewerProtocol()))
                            .cachePolicy(CachePolicy.CACHING_DISABLED)
                            .build())
                    .comment(c.getDescription())
                    .build();

            // Attach a WAF to the distribution
            CfnResource cfnDistribution = (CfnResource) distribution.getNode().getDefaultChild();
            cfnDistribution.addPropertyOverride("DistributionConfig.WebACLId", webAcl.getAttrArn());


            // Add record
            ARecord aRecord = ARecord.Builder.create(this, "AliasRecord")
                    .zone(hostedZone)
                    .recordName(c.getRecord())
                    .target(RecordTarget.fromAlias(new CloudFrontTarget(distribution)))
                    .build();

        });
    }

}

