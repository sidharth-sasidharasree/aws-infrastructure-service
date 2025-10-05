package com.aws.infra.cdk.models.networking;

import lombok.Getter;

@Getter
public class Route53Config {

    private String name;
    private String description;
    private String removalPolicy;
}
