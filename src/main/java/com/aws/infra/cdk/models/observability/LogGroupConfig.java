package com.aws.infra.cdk.models.observability;

import lombok.Getter;

import java.util.List;

@Getter
public class LogGroupConfig {

    private String name;
    private String retention;
    private String removalPolicy;
}
