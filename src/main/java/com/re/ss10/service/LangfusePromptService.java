package com.re.ss10.service;

import com.re.ss10.config.PromptRegistryProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Truy xuất prompt từ Langfuse Prompt Registry theo name/label.
 * API: GET /api/public/prompts/{name}?label={label} (Langfuse SDK)
 */
@Service
public class LangfusePromptService {

    private final String baseUrl;
    private final RestTemplate restTemplate;

    public LangfusePromptService(PromptRegistryProperties properties, RestTemplateBuilder builder) {
        this.baseUrl = properties.getBaseUrl();
        String auth = "Basic " + Base64.getEncoder()
                .encodeToString((properties.getPublicKey() + ":" + properties.getSecretKey()).getBytes(StandardCharsets.UTF_8));
        this.restTemplate = builder
                .defaultHeader("Authorization", auth)
                .build();
    }

    public String fetchPrompt(String name, String label) {
        String url = baseUrl + "/api/public/prompts/" + name + "?label=" + label;
        try {
            Map<?, ?> body = restTemplate.getForObject(url, Map.class);
            if (body == null) {
                return fallbackPrompt();
            }
            Object prompt = body.get("prompt");
            if (prompt instanceof List<?> elements) {
                StringBuilder sb = new StringBuilder();
                for (Object element : elements) {
                    if (element instanceof Map<?, ?> part && part.containsKey("content")) {
                        sb.append(part.get("content"));
                    }
                }
                if (!sb.isEmpty()) {
                    return sb.toString();
                }
            }
            return prompt == null ? fallbackPrompt() : String.valueOf(prompt);
        } catch (Exception e) {
            return fallbackPrompt();
        }
    }

    /**
     * Fallback khi chưa tạo prompt trên registry hoặc network lỗi.
     */
    public String fallbackPrompt() {
        return """
                Bạn là trợ lý chuyển tiền RikkeiPay. Trích xuất ý định giao dịch từ câu lệnh của khách hàng.
                Chỉ trả về JSON hợp lệ, không thêm bất kỳ văn bản hay markdown nào xung quanh.
                """;
    }
}