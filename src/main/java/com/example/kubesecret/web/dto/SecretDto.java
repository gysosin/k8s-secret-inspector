package com.example.kubesecret.web.dto;

import java.util.Collections;
import java.util.Map;

public class SecretDto {

    private final String name;
    private final String namespace;
    private final Map<String, String> labels;
    private final Map<String, String> data;

    public SecretDto(String name, String namespace, Map<String, String> labels, Map<String, String> data) {
        this.name = name;
        this.namespace = namespace;
        this.labels = labels == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(labels);
        this.data = data == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(data);
    }

    public String getName() {
        return name;
    }

    public String getNamespace() {
        return namespace;
    }

    public Map<String, String> getLabels() {
        return labels;
    }

    public Map<String, String> getData() {
        return data;
    }
}
