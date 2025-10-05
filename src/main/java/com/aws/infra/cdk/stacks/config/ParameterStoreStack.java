package com.aws.infra.cdk.stacks.config;

import com.aws.infra.cdk.models.config.ParameterConfig;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.ssm.CfnParameter;
import software.amazon.awscdk.services.ssm.ParameterTier;
import software.amazon.awscdk.services.ssm.StringParameter;
import software.constructs.Construct;

import java.util.List;

public class ParameterStoreStack extends Stack {

    public ParameterStoreStack(final Construct scope, final String id, final StackProps props, List<ParameterConfig> config) {
        super(scope, id, props);
        config.forEach(c -> {
            if (c.getIsSecure()) {
                CfnParameter.Builder.create(this, "MySecureParam")
                        .name(c.getName())
                        .type("SecureString")
                        .tier(c.getTier())
                        .value(c.getValue())
                        .build();
            } else {
                StringParameter.Builder.create(this, "MySecretParam")
                        .parameterName(c.getName())
                        .stringValue(c.getValue())
                        .tier(ParameterTier.valueOf(c.getTier()))
                        .description(c.getDescription())
                        .build();
            }
        });
    }
}
