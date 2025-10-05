package com.aws.infra.cdk.models.storage;

import lombok.Getter;
import software.amazon.awscdk.services.ecr.RepositoryEncryption;

import java.util.List;

@Getter
public class S3Config {

        private String name;
        private String encryption;
        private boolean versioned;
        private String removalPolicy;
        private boolean autoDelete;
        private WebsiteConfiguration websiteConfiguration;
        private PublicAccessBlockConfiguration publicAccessBlockConfiguration;

    @Getter
    public static class WebsiteConfiguration {
        private String indexDocument;
        private String errorDocument;
    }

    @Getter
    public static class PublicAccessBlockConfiguration {
        private boolean restrictPublicAccessBuckets;
        private boolean blockPublicAcls;
        private boolean blockPublicPolicy;
        private boolean ignorePublicAcls;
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
