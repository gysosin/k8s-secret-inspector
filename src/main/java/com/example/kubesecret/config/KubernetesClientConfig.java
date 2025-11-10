package com.example.kubesecret.config;

import java.io.FileReader;
import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.openapi.apis.CoreV1Api;
import io.kubernetes.client.util.ClientBuilder;
import io.kubernetes.client.util.KubeConfig;

@Configuration
public class KubernetesClientConfig {

    @Value("${kubernetes.mode:kubeconfig}")
    private String accessMode;

    @Value("${kubernetes.kubeconfig-path:}")
    private String configuredKubeconfigPath;

    @Bean
    public ApiClient apiClient() throws IOException {
        ApiClient client;
        if ("incluster".equalsIgnoreCase(accessMode)) {
            client = ClientBuilder.standard().build();
        } else {
            String kubeConfigPath = resolveKubeConfigPath();
            KubeConfig kubeConfig = KubeConfig.loadKubeConfig(new FileReader(kubeConfigPath));
            client = ClientBuilder.kubeconfig(kubeConfig).build();
        }
        io.kubernetes.client.openapi.Configuration.setDefaultApiClient(client);
        return client;
    }

    @Bean
    public CoreV1Api coreV1Api(ApiClient apiClient) {
        return new CoreV1Api(apiClient);
    }

    private String resolveKubeConfigPath() {
        if (configuredKubeconfigPath != null && !configuredKubeconfigPath.isBlank()) {
            return configuredKubeconfigPath;
        }
        String envPath = System.getenv("KUBECONFIG");
        if (envPath != null && !envPath.isBlank()) {
            return envPath;
        }
        return System.getProperty("user.home") + "/.kube/config";
    }
}
