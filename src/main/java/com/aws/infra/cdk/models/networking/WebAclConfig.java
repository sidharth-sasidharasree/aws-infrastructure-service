package com.aws.infra.cdk.models.networking;

import lombok.Getter;

@Getter
public class WebAclConfig {

    private String name;
    private String metricName;
    private Boolean cloudwatchMetricsEnabled;
    private Boolean sampledRequestsEnabled;
    private String scope;
    private String description;
}
