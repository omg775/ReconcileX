package com.reconcilex.payment.model;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentRequestDTO {
    private String idempotencyKey;
    private String userId;
    private String targetBankAccountId;
    private BigDecimal amount;
    private String currency;
}
