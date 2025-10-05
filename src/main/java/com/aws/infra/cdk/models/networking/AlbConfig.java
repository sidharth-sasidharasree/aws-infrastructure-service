package com.aws.infra.cdk.models.networking;

import lombok.Getter;

import java.util.List;

@Getter
public class AlbConfig {

    private String name;
    private String domainName;
    private List<TargetGroup> targetGroups;
    private CertificateConfig certificate;
    private String record;
    private Listener listener;

    @Getter
    public static class Listener {
        private Integer port;
        private Integer fixedResponse;
        private String contentType;
        private String messageBody;
    }

    @Getter
    public static class CertificateConfig {

        private String name;
        private String validationMethod;
    }

    @Getter
    public static class TargetGroup {
        private String name;
        private String type;
        private String protocol;
        private int port;
        private String listenerPath;
        private int priority;
    }
}
