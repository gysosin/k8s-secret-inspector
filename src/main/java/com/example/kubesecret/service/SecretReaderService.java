package com.example.kubesecret.service;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.kubesecret.web.dto.SecretDto;

import io.kubernetes.client.openapi.ApiException;
import io.kubernetes.client.openapi.apis.CoreV1Api;
import io.kubernetes.client.openapi.models.V1ObjectMeta;
import io.kubernetes.client.openapi.models.V1Secret;
import io.kubernetes.client.openapi.models.V1SecretList;

@Service
public class SecretReaderService {

    private final CoreV1Api coreV1Api;

    public SecretReaderService(CoreV1Api coreV1Api) {
        this.coreV1Api = coreV1Api;
    }

    public SecretDto getSecret(String namespace, String name) throws ApiException {
        V1Secret secret = coreV1Api.readNamespacedSecret(name, namespace, null);
        if (secret == null || secret.getMetadata() == null) {
            throw notFound(namespace, name);
        }
        return mapSecret(secret);
    }

    public List<SecretDto> listSecrets(String namespace) throws ApiException {
        V1SecretList list =
                coreV1Api.listNamespacedSecret(
                        namespace,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        false);
        if (list.getItems() == null) {
            return Collections.emptyList();
        }
        return list.getItems().stream()
                .filter(secret -> secret.getMetadata() != null)
                .map(this::mapSecret)
                .collect(Collectors.toList());
    }

    public List<SecretDto> listAllSecrets() throws ApiException {
        V1SecretList list =
                coreV1Api.listSecretForAllNamespaces(
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        false);
        if (list.getItems() == null) {
            return Collections.emptyList();
        }
        return list.getItems().stream()
                .filter(secret -> secret.getMetadata() != null)
                .map(this::mapSecret)
                .collect(Collectors.toList());
    }

    private SecretDto mapSecret(V1Secret secret) {
        V1ObjectMeta metadata = secret.getMetadata();
        Map<String, String> decodedData = decodeData(secret.getData());
        Map<String, String> mergedData = new LinkedHashMap<>(decodedData);
        if (secret.getStringData() != null) {
            mergedData.putAll(secret.getStringData());
        }
        return new SecretDto(
                metadata.getName(),
                metadata.getNamespace(),
                metadata.getLabels(),
                mergedData);
    }

    private Map<String, String> decodeData(Map<String, byte[]> data) {
        if (data == null || data.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> decoded = new LinkedHashMap<>();
        data.forEach((key, value) -> {
            if (key != null && value != null) {
                decoded.put(key, new String(value, StandardCharsets.UTF_8));
            }
        });
        return decoded;
    }

    private ApiException notFound(String namespace, String name) {
        String message = String.format("Secret %s/%s not found", namespace, name);
        return new ApiException(message, 404, null, "{\"message\":\"" + message + "\"}");
    }
}
