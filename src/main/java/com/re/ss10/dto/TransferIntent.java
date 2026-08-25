package com.re.ss10.dto;

/**
 * Kết quả structured output: ý định chuyển tiền trích xuất từ câu lệnh khách hàng.
 */
public record TransferIntent(
        String to,
        double amount,
        String bank,
        String status,
        String reason
) {
    public static TransferIntent invalid(String reason) {
        return new TransferIntent("", 0, "", "rejected", reason);
    }
}