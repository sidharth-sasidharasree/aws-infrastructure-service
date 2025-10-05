package com.aws.infra.cdk.models.compute;

import lombok.Getter;

@Getter
public class MicroServiceConfig {

    private String name;
    private String alb;
    private Integer desiredCount;
    private Boolean assignPublicIp;
    private String cluster;
    private Integer listenerPort;
    private String ecrRepo;
    private Integer cpu;
    private Integer memory;
    private Boolean publicLoadBalancer;
    private LogGroupConfig logGroup;

    @Getter
    public static class LogGroupConfig {

        private String name;
        private String retention;
        private String removalPolicy;
    }
}
