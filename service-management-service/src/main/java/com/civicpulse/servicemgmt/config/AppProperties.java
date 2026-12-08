package com.civicpulse.servicemgmt.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Storage storage, Signing signing) {

    public record Storage(String root) { }

    public record Signing(String keystorePath, String keystorePassword,
                          String keyAlias, String signerName) { }

    public Path storageRoot() {
        return Path.of(storage.root());
    }
}