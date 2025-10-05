package com.aws.infra.cdk.models.compute;

import lombok.Getter;
import software.amazon.awscdk.services.ecr.RepositoryEncryption;

@Getter
public class EcrConfig {

    private String name;
    private String tagMutable;
    private String encryption;
    private String removalPolicy;
    private LifeCyclePolicy lifeCyclePolicy;

    @Getter
    public static class LifeCyclePolicy {
        private int maxImageCount;
        private int rulePriority;
        private String description;
    }

    public static RepositoryEncryption getEncryption(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Encryption value cannot be null");
        }

        return switch (value.toUpperCase()) {
            case "AES_256" -> RepositoryEncryption.AES_256;
            case "KMS" -> RepositoryEncryption.KMS;
            case "KMS_DSSE" -> RepositoryEncryption.KMS_DSSE;
            default -> throw new IllegalArgumentException("Unknown encryption type: " + value);
        };
    }
}

