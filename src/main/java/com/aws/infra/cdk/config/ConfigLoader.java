package com.aws.infra.cdk.config;

import java.io.InputStream;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

public class ConfigLoader {
	public static EnvironmentConfig load(String envName) {
		try (InputStream in = ConfigLoader.class.getResourceAsStream("/" + envName + ".yml")) {
			if (in == null)
				throw new RuntimeException("Config file not found: " + envName + ".yml");
			ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
			return mapper.readValue(in, EnvironmentConfig.class);
		} catch (Exception e) {
			throw new RuntimeException("Failed to load config for env: " + envName, e);
		}
	}
}
