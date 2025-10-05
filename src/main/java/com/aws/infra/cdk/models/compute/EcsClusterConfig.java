package com.aws.infra.cdk.models.compute;

import lombok.Getter;

@Getter
public class EcsClusterConfig {

    private Cluster cluster;

    @Getter
    public static class Cluster {
        private String name;
        private String containerInsights;
    }

}
