package com.aws.infra.cdk.config;

import java.util.List;
import java.util.Map;

import com.aws.infra.cdk.models.compute.EcsClusterConfig;
import com.aws.infra.cdk.models.compute.MicroServiceConfig;
import com.aws.infra.cdk.models.config.ParameterConfig;
import com.aws.infra.cdk.models.networking.AlbConfig;
import com.aws.infra.cdk.models.networking.Route53Config;
import com.aws.infra.cdk.models.networking.VpcConfig;
import com.aws.infra.cdk.models.networking.WebAclConfig;
import com.aws.infra.cdk.models.observability.LogGroupConfig;
import com.aws.infra.cdk.models.security.CertificateConfig;
import com.aws.infra.cdk.models.database.AuroraRdsConfig;
import com.aws.infra.cdk.models.compute.EcrConfig;
import com.aws.infra.cdk.models.storage.S3Config;
import com.aws.infra.cdk.models.ui.UIConfig;
import lombok.Getter;

@Getter
public class EnvironmentConfig {
	private Map<String, String> tags;
	private String envName;
	private String region;
	private String globalRegion;
	private String account;
	private List<ActiveConfig> activeStacks;
	private NetworkingConfig networking;
	private SecurityConfig security;
	private StorageConfig storage;
	private DatabaseConfig database;
	private ComputeConfig compute;
	private ObservabilityConfig observability;
	private UIConfig ui;
	private List<ParameterConfig> parameter;
	private List<MicroServiceConfig> microservice;

	@Getter
	public static class ActiveConfig {
		private String name;
		private List<String> dependsOn;
	}

	@Getter
	public static class NetworkingConfig {
		private VpcConfig vpc;
		private Route53Config route53;
		private AlbConfig alb;
		private WebAclConfig webAcl;
	}

	@Getter
	public static class StorageConfig{
		private List<S3Config> s3;
	}

	@Getter
	public static class DatabaseConfig{
		private AuroraRdsConfig aurora;
	}


	@Getter
	public static class ComputeConfig{
		private List<EcrConfig> ecr;
		private EcsClusterConfig ecs;
	}

	@Getter
	public static class ObservabilityConfig{
		private List<LogGroupConfig> logGroup;
	}

	@Getter
	public static class SecurityConfig{
		private List<CertificateConfig> certificate;
	}

}
