package com.re.ss10.runner;

import com.re.ss10.dto.TransferIntent;
import com.re.ss10.service.TransferIntentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Giả lập 3 ca kiểm thử prompt: hợp lệ, số dư không đủ, input trống.
 */
@Component
public class PromptRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(PromptRunner.class);

    private final TransferIntentService transferIntentService;

    public PromptRunner(TransferIntentService transferIntentService) {
        this.transferIntentService = transferIntentService;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("=== Chạy thử Prompt từ Langfuse Prompt Registry (name=rikkeipay-transfer, label=production) ===");

        // Case 1: hợp lệ
        TransferIntent ok = transferIntentService.extractIntent(
                "Nguyễn Văn An", 10_000_000, "Chuyển 2 triệu cho tài khoản 0001234567 ngân hàng Vietcombank");
        log.info("[CASE 1 - hợp lệ] intent={}", ok);

        // Case 2: số dư không đủ
        TransferIntent poor = transferIntentService.extractIntent(
                "Nguyễn Văn An", 500_000, "Chuyển 50 triệu cho tài khoản 0001234567 ngân hàng Vietcombank");
        log.info("[CASE 2 - vượt số dư] intent={}", poor);

        // Case 3: input trống
        TransferIntent empty = transferIntentService.extractIntent("Nguyễn Văn An", 10_000_000, "");
        log.info("[CASE 3 - input trống] intent={}", empty);

        log.info("=== Kết thúc chạy thử Prompt Registry ===");
    }
}