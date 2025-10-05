package com.aws.infra.cdk;

import com.aws.infra.cdk.core.StackOrchestrator;
import software.amazon.awscdk.App;

public class MainApp {

	public static void main(final String[] args) {
		String environment = (args.length != 0) ? args[0] : "dev";
		App app = new App();
		StackOrchestrator orchestrator = new StackOrchestrator(app);
		orchestrator.createStacks(environment);
		app.synth();
	}
}
