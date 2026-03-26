package com.shopsphere.payment.dto;


import com.shopsphere.payment.enums.PaymentMethod;
import com.shopsphere.payment.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PaymentStatusResponse {
    private String paymentId;
    private String orderId;
    private String customerId;
    private BigDecimal amount;
    private String currency;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private String providerName;
    private String providerOrderId;
    private String providerPaymentId;
    private String failureReason;
}