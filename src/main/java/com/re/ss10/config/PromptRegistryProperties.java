package com.re.ss10.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Cấu hình Langfuse Prompt Registry: tên prompt và label/version cần truy xuất.
 */
@ConfigurationProperties(prefix = "langfuse.registry")
public class PromptRegistryProperties {

    private String baseUrl;
    private String publicKey;
    private String secretKey;
    private String transferPromptName = "rikkeipay-transfer";
    private String transferPromptLabel = "production";

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getPublicKey() {
        return publicKey;
    }

    public void setPublicKey(String publicKey) {
        this.publicKey = publicKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getTransferPromptName() {
        return transferPromptName;
    }

    public void setTransferPromptName(String transferPromptName) {
        this.transferPromptName = transferPromptName;
    }

    public String getTransferPromptLabel() {
        return transferPromptLabel;
    }

    public void setTransferPromptLabel(String transferPromptLabel) {
        this.transferPromptLabel = transferPromptLabel;
    }
}