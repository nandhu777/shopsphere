package com.shopsphere.payment.dto;

import com.shopsphere.payment.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentInitiateRequest {

    @NotBlank
    private String orderId;

    @NotBlank
    private String customerId;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    @NotBlank
    private String currency; // INR

    @NotNull
    private PaymentMethod paymentMethod;

    // Optional URLs for frontend navigation if needed later
    private String returnUrl;
    private String cancelUrl;
}