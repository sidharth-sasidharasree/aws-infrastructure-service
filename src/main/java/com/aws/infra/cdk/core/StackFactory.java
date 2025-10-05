package com.aws.infra.cdk.core;

import com.aws.infra.cdk.config.EnvironmentConfig;
import com.aws.infra.cdk.stacks.compute.MicroServiceStack;
import com.aws.infra.cdk.stacks.ui.UIHostingStack;
import com.aws.infra.cdk.stacks.compute.EcrStack;
import com.aws.infra.cdk.stacks.compute.EcsClusterStack;
import com.aws.infra.cdk.stacks.config.ParameterStoreStack;
import com.aws.infra.cdk.stacks.networking.AlbStack;
import com.aws.infra.cdk.stacks.networking.NetworkStack;
import com.aws.infra.cdk.stacks.database.AuroraRdsStack;
import com.aws.infra.cdk.stacks.storage.S3Stack;
import com.aws.infra.cdk.utils.TagBuilder;

import org.jetbrains.annotations.NotNull;
import software.amazon.awscdk.Environment;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.constructs.Construct;

public class StackFactory {

	private final Construct scope;

	public StackFactory(Construct scope){
		this.scope = scope;
	}

	public Stack createStack(String stackType, EnvironmentConfig config) {
		Stack stack;
		String region = setRegion(stackType, config);
		StackProps props = getStackProps(stackType, config, region);
        stack = switch (stackType) {
            case "networking" ->
                    new NetworkStack(scope, "NetworkStack-" + config.getEnvName(), props, config.getNetworking());
			case "s3" ->
					new S3Stack(scope, "StorageStack-" + config.getEnvName(), props, config.getStorage().getS3());
			case "ui" ->
					new UIHostingStack(scope, "UIHostingStack-" + config.getEnvName(), props, config.getUi());
            case "alb" ->
                    new AlbStack(scope, "AlbStack-" + config.getEnvName(), props, config.getNetworking().getVpc(), config.getNetworking().getAlb());
            case "aurora" ->
                    new AuroraRdsStack(scope, "DatabaseStack-" + config.getEnvName(), props, config.getNetworking().getVpc(), config.getDatabase().getAurora());
            case "ecr" ->
					new EcrStack(scope, "EcrStack-" + config.getEnvName(), props, config.getCompute().getEcr());
            case "ecsCluster" ->
                    new EcsClusterStack(scope, "EcsClusterStack-" + config.getEnvName(), props, config.getCompute().getEcs(), config.getNetworking().getVpc());
			case "microservice" ->
					new MicroServiceStack(scope, "MicroServiceStack-" + config.getEnvName(), props, config.getMicroservice(), config.getNetworking().getVpc());
            case "parameter" ->
                    new ParameterStoreStack(scope, "ParameterStoreStack-" + config.getEnvName(), props, config.getParameter());
            default -> throw new IllegalArgumentException("Unknown stack type: " + stackType);
        };
		TagBuilder.create().addCommonTags(config.getTags()).apply(stack);
		return stack;
	}

	private static String setRegion(String stackType, EnvironmentConfig config) {
		return stackType.equals("ui") ? config.getGlobalRegion() : config.getRegion();
	}

	private static @NotNull StackProps getStackProps(String stackType, EnvironmentConfig config, String region) {
		return StackProps.builder()
				.env(Environment.builder().account(config.getAccount()).region(region).build())
				.description(stackType + " stack for " + config.getEnvName()).build();
	}
}
