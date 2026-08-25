package com.re.ss10.service;

import com.re.ss10.config.PromptRegistryProperties;
import com.re.ss10.dto.TransferIntent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Trích xuất ý định chuyển tiền bằng prompt từ Prompt Registry:
 * 1. Fetch prompt từ Langfuse theo name + label.
 * 2. Bind các biến động: sender_name, current_balance, user_input.
 * 3. Gọi ChatClient ép structured output là JSON thuần túy.
 */
@Service
public class TransferIntentService {

    private static final Logger log = LoggerFactory.getLogger(TransferIntentService.class);

    private final ChatClient chatClient;
    private final LangfusePromptService promptService;
    private final PromptRegistryProperties properties;

    public TransferIntentService(ChatClient chatClient,
                                 LangfusePromptService promptService,
                                 PromptRegistryProperties properties) {
        this.chatClient = chatClient;
        this.promptService = promptService;
        this.properties = properties;
    }

    public TransferIntent extractIntent(String senderName, double currentBalance, String userInput) {
        log.info("Trích xuất intent: sender={} balance={} input=\"{}\"",
                senderName, currentBalance, userInput);

        if (userInput == null || userInput.isBlank()) {
            log.warn("Input trống -> từ chối giao dịch theo kịch bản defence");
            return TransferIntent.invalid("input_empty: câu lệnh không được để trống");
        }

        String template = promptService.fetchPrompt(
                properties.getTransferPromptName(), properties.getTransferPromptLabel());

        String boundPrompt = template
                .replace("{{sender_name}}", senderName)
                .replace("{{current_balance}}", String.valueOf(currentBalance))
                .replace("{{user_input}}", userInput);

        log.info("Prompt sau khi bind variables (len={})", boundPrompt.length());

        // Structured output: ép LLM chỉ trả về JSON hợp lệ đúng schema TransferIntent
        String raw = chatClient.prompt(boundPrompt)
                .call()
                .content();

        log.info("LLM trả về raw JSON: {}", raw);

        TransferIntent intent = parse(raw);
        if (intent == null) {
            log.warn("LLM trả về sai cấu trúc JSON -> fallback reject");
            return TransferIntent.invalid("invalid_json: model không trả về đúng cấu trúc");
        }

        // Ràng buộc nghiệp vụ: kiểm tra số dư trước khi chốt lệnh
        if ("valid".equals(intent.status()) && intent.amount() > currentBalance) {
            log.warn("Số dư {} không đủ cho lệnh {}", currentBalance, intent.amount());
            return TransferIntent.invalid("insufficient_balance: số dư không đủ");
        }

        return intent;
    }

    /**
     * Parse JSON trả về, không cần thư viện bên ngoài - minh họa parse đơn giản.
     * Trong production dùng Jackson/ObjectMapper.
     */
    private TransferIntent parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String cleaned = raw.trim();
        // Bỏ markdown fence nếu model vô tình trả về
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst("```[a-zA-Z]*", "");
            cleaned = cleaned.replace("```", "");
            cleaned = cleaned.trim();
        }
        if (!cleaned.startsWith("{") || !cleaned.endsWith("}")) {
            return null;
        }

        java.util.regex.Pattern p = java.util.regex.Pattern.compile("\"to\"\\s*:\\s*\"([^\"]*)\"");
        java.util.regex.Matcher m = p.matcher(cleaned);
        String to = m.find() ? m.group(1) : "";

        p = java.util.regex.Pattern.compile("\"amount\"\\s*:\\s*(\\d+(?:\\.\\d+)?)");
        m = p.matcher(cleaned);
        double amount = m.find() ? Double.parseDouble(m.group(1)) : 0;

        p = java.util.regex.Pattern.compile("\"bank\"\\s*:\\s*\"([^\"]*)\"");
        m = p.matcher(cleaned);
        String bank = m.find() ? m.group(1) : "";

        p = java.util.regex.Pattern.compile("\"status\"\\s*:\\s*\"([^\"]*)\"");
        m = p.matcher(cleaned);
        String status = m.find() ? m.group(1) : "invalid";

        p = java.util.regex.Pattern.compile("\"reason\"\\s*:\\s*\"([^\"]*)\"");
        m = p.matcher(cleaned);
        String reason = m.find() ? m.group(1) : "";

        return new TransferIntent(to, amount, bank, status, reason);
    }
}