package com.aws.infra.cdk.utils;

import java.util.HashMap;
import java.util.Map;

import software.amazon.awscdk.Tags;
import software.constructs.Construct;
 
public class TagBuilder {
 
	private TagBuilder() {}
	
	public static TagBuilder create() {
		return new TagBuilder();
	}
	
    private final Map<String, String> tags = new HashMap<>();
 
    public TagBuilder addCommonTags(Map<String, String> commonTags) {
        if (commonTags != null) {
            tags.putAll(commonTags);
        }
        return this;
    }
 
    public TagBuilder addCustomTags(Map<String, String> customTags) {
        if (customTags != null) {
            tags.putAll(customTags);
        }
        return this;
    }
 
    public void apply(Construct resource) {
        tags.forEach((key, value)->Tags.of(resource).add(key, value));
    }
}
