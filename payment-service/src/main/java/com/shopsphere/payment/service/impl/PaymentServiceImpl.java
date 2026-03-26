package com.shopsphere.payment.service.impl;


import com.shopsphere.payment.dto.PaymentStatusResponse;
import com.shopsphere.payment.entity.PaymentTransaction;
import com.shopsphere.payment.exception.PaymentException;
import com.shopsphere.payment.repository.PaymentTransactionRepository;
import com.shopsphere.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentTransactionRepository repository;

    @Override
    public PaymentStatusResponse getPaymentStatus(String paymentId) {
        PaymentTransaction tx = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentException("Payment not found"));

        return PaymentStatusResponse.builder()
                .paymentId(tx.getId())
                .orderId(tx.getOrderId())
                .customerId(tx.getCustomerId())
                .amount(tx.getAmount())
                .currency(tx.getCurrency())
                .paymentMethod(tx.getPaymentMethod())
                .status(tx.getStatus())
                .providerName(tx.getProviderName())
                .providerOrderId(tx.getProviderOrderId())
                .providerPaymentId(tx.getProviderPaymentId())
                .failureReason(tx.getFailureReason())
                .build();
    }
}