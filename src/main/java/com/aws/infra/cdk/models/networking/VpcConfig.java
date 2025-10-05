package com.aws.infra.cdk.models.networking;

import lombok.Getter;

import java.util.List;

@Getter
public class VpcConfig {

    private String id;
    private String name;
    private String cidr;
    private List<SubnetConfig> subnets;
    private DbSubnetConfig dbSubnetGroup;

    @Getter
    public static class SubnetConfig {
        private String id;
        private String name;
        private String cidr;
        private String type;
    }

    @Getter
    public static class DbSubnetConfig {
        private String name;
        private String description;
    }
}
