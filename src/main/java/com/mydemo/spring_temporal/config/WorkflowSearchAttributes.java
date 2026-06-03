package com.mydemo.spring_temporal.config;

import io.temporal.common.SearchAttributeKey;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class WorkflowSearchAttributes {

    // Store the generated typed keys globally after reading from YML
    private static final Map<String, SearchAttributeKey<String>> keysMap = new ConcurrentHashMap<>();

    public static void init(Set<String> attributeNames) {
        for (String name : attributeNames) {
            keysMap.put(name, SearchAttributeKey.forKeyword(name));
        }
    }

    /**
     * Safely retrieves a SearchAttributeKey by its YAML property name.
     */
    public static SearchAttributeKey<String> getKey(String name) {
        SearchAttributeKey<String> key = keysMap.get(name);
        if (key == null) {
            throw new IllegalArgumentException("Search attribute '" + name + "' is not registered in application.yml");
        }
        return key;
    }
}