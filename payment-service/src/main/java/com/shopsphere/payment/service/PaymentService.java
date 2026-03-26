package com.shopsphere.payment.service;


import com.shopsphere.payment.dto.PaymentStatusResponse;

public interface PaymentService {
    PaymentStatusResponse getPaymentStatus(String paymentId);
}