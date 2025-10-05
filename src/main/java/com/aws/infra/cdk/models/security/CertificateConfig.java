package com.aws.infra.cdk.models.security;

import lombok.Getter;

@Getter
public class CertificateConfig {

    private String name;
    private String domainName;
    private String hostedZoneDomain;
    private String validationMethod;
    private String region;
    private DomainValidationOptions domainValidationOptions;

    @Getter
    public static class DomainValidationOptions {
        private String domainName;
    }
}
