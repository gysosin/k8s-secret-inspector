package com.example.kubesecret.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.kubesecret.service.SecretReaderService;
import com.example.kubesecret.web.dto.SecretDto;

import io.kubernetes.client.openapi.ApiException;

@RestController
@RequestMapping("/api/secrets")
public class SecretController {

    private final SecretReaderService secretReaderService;

    public SecretController(SecretReaderService secretReaderService) {
        this.secretReaderService = secretReaderService;
    }

    @GetMapping
    public ResponseEntity<?> getSecrets(
            @RequestParam(required = false) String namespace,
            @RequestParam(required = false) String name,
            @RequestParam(name = "allNamespaces", defaultValue = "false") boolean allNamespaces)
            throws ApiException {

        if (allNamespaces) {
            List<SecretDto> secrets = secretReaderService.listAllSecrets();
            return ResponseEntity.ok(secrets);
        }

        if (!StringUtils.hasText(namespace)) {
            return ResponseEntity.badRequest().body("namespace is required when allNamespaces=false");
        }

        if (StringUtils.hasText(name)) {
            SecretDto secret = secretReaderService.getSecret(namespace, name);
            return ResponseEntity.ok(secret);
        }

        List<SecretDto> secrets = secretReaderService.listSecrets(namespace);
        return ResponseEntity.ok(secrets);
    }
}
