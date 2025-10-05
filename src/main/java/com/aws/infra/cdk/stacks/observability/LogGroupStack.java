package com.aws.infra.cdk.stacks.observability;

import com.aws.infra.cdk.models.observability.LogGroupConfig;
import software.amazon.awscdk.RemovalPolicy;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.logs.LogGroup;
import software.amazon.awscdk.services.logs.RetentionDays;
import software.constructs.Construct;

import java.util.List;

public class LogGroupStack extends Stack {

    public LogGroupStack(final Construct scope, final String id, final StackProps props, List<LogGroupConfig> config){
        super(scope, id, props);
        config.forEach(l->{
            LogGroup logGroup = LogGroup.Builder.create(this, l.getName())
                    .logGroupName(l.getName())
                    .retention(RetentionDays.valueOf(l.getRetention()))
                    .removalPolicy(RemovalPolicy.valueOf(l.getRemovalPolicy()))
                    .build();
        });
    }
}
