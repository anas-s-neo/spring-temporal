package com.mydemo.spring_temporal.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Getter
@Component
@ConfigurationProperties(prefix = "temporal.search-attributes")
public class SearchAttributesProperties {

    /**
     * Map of attributeName -> typeName (e.g. "userId" -> "KEYWORD").
     */
    private Map<String, String> attributes = new HashMap<>();

    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes;
    }
}