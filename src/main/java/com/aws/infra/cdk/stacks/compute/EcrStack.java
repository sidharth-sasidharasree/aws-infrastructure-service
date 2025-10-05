package com.aws.infra.cdk.stacks.compute;

import com.aws.infra.cdk.models.compute.EcrConfig;
import software.amazon.awscdk.RemovalPolicy;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.ecr.LifecycleRule;
import software.amazon.awscdk.services.ecr.Repository;
import software.amazon.awscdk.services.ecr.TagMutability;
import software.amazon.awscdk.services.ecr.TagStatus;
import software.constructs.Construct;

import java.util.List;

public class EcrStack extends Stack {

    public EcrStack(final Construct scope, final String id, final StackProps props, List<EcrConfig> config) {
        super(scope, id, props);
        config.forEach(r->{
            Repository repository = Repository.Builder.create(this, r.getName())
                    .repositoryName(r.getName())
                    .imageTagMutability(TagMutability.valueOf(r.getTagMutable()))
                    .encryption(EcrConfig.getEncryption(r.getEncryption()))
                    .lifecycleRules(List.of(
                            LifecycleRule.builder()
                                    .maxImageCount(r.getLifeCyclePolicy().getMaxImageCount())
                                    .rulePriority(r.getLifeCyclePolicy().getRulePriority())
                                    .description(r.getLifeCyclePolicy().getDescription())
                                    .tagStatus(TagStatus.ANY)
                                    .build()
                    ))
                    .removalPolicy(RemovalPolicy.valueOf(r.getRemovalPolicy())) // Optional: retain repo on stack delete
                    .build();
        });
    }
}
