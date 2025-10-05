package com.aws.infra.cdk.core;

import com.aws.infra.cdk.config.ConfigLoader;
import com.aws.infra.cdk.config.EnvironmentConfig;
import org.jetbrains.annotations.NotNull;
import software.amazon.awscdk.Stack;
import software.constructs.Construct;

import java.util.HashMap;
import java.util.Map;

public class StackOrchestrator {

    private final StackFactory factory;
    private final Map<String, Stack> stackMap = new HashMap<>();

    public StackOrchestrator(Construct scope){
        this.factory = new StackFactory(scope);
    }

    public void createStacks(String env) {
        EnvironmentConfig config = ConfigLoader.load(env);
        config.getActiveStacks().forEach(s -> {
            Stack stack = factory.createStack(s.getName(), config);
            stackMap.put(s.getName(), stack);
        });
        addDependencies(config);
    }

    private void addDependencies(@NotNull EnvironmentConfig config) {
        for(EnvironmentConfig.ActiveConfig activeConfig: config.getActiveStacks()){
            if(null != activeConfig.getDependsOn() && !activeConfig.getDependsOn().isEmpty()){
                Stack stack = stackMap.get(activeConfig.getName());
                for(String dependency: activeConfig.getDependsOn()) {
                    stack.addDependency(stackMap.get(dependency));
                }
            }
        }
    }
}
