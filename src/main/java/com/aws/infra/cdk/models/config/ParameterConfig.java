package com.aws.infra.cdk.models.config;

import lombok.Getter;

@Getter
public class ParameterConfig {

    private String name;
    private String value;
    private String description;
    private String tier;
    private Boolean isSecure;
}
