package com.aws.infra.cdk.models.database;

import lombok.Getter;
import java.util.List;

@Getter
public class AuroraRdsConfig {

    private String name;
    private String engine;
    private String username;
    private String password;
    private Boolean dataApi;
    private Boolean deletionProtection;
    private Boolean performanceInsights;
    private Boolean encrypted;
    private InstanceConfig instances;

    @Getter
    public static class InstanceConfig {
        private Instance writer;
        private List<Instance> readers;
    }

    @Getter
    public static class Instance {
        private String instanceClass;
        private String instanceType;
    }
}
