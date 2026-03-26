package com.shopsphere.payment.service.impl;


import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.shopsphere.payment.config.RazorpayProperties;
import com.shopsphere.payment.dto.PaymentInitiateRequest;
import com.shopsphere.payment.dto.RazorpayInitiateResponse;
import com.shopsphere.payment.dto.RazorpayVerifyRequest;
import com.shopsphere.payment.entity.PaymentTransaction;
import com.shopsphere.payment.enums.PaymentStatus;
import com.shopsphere.payment.exception.PaymentException;
import com.shopsphere.payment.repository.PaymentTransactionRepository;
import com.shopsphere.payment.service.RazorpayService;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RazorpayServiceImpl implements RazorpayService {

    private static final String PROVIDER_NAME = "RAZORPAY";

    private final RazorpayClient razorpayClient;
    private final RazorpayProperties razorpayProperties;
    private final PaymentTransactionRepository repository;

    @Override
    public RazorpayInitiateResponse createOrder(PaymentInitiateRequest request) {
        try {
            repository.findByOrderId(request.getOrderId()).ifPresent(existing -> {
                throw new PaymentException("Order already exists for orderId: " + request.getOrderId());
            });

            PaymentTransaction tx = new PaymentTransaction();
            tx.setOrderId(request.getOrderId());
            tx.setCustomerId(request.getCustomerId());
            tx.setAmount(request.getAmount());
            tx.setCurrency(request.getCurrency());
            tx.setPaymentMethod(request.getPaymentMethod());
            tx.setStatus(PaymentStatus.CREATED);
            tx.setProviderName(PROVIDER_NAME);

            tx = repository.save(tx);

            JSONObject options = new JSONObject();
            options.put("amount", toSubunit(request.getAmount()));
            options.put("currency", request.getCurrency());
            options.put("receipt", request.getOrderId());
            options.put("payment_capture", 1);

            Order razorpayOrder = razorpayClient.orders.create(options);

            tx.setProviderOrderId(razorpayOrder.get("id"));
            tx.setStatus(PaymentStatus.PENDING);
            repository.save(tx);

            return RazorpayInitiateResponse.builder()
                    .paymentId(tx.getId())
                    .orderId(tx.getOrderId())
                    .razorpayOrderId(tx.getProviderOrderId())
                    .razorpayKey(razorpayProperties.getKeyId())
                    .currency(tx.getCurrency())
                    .amount(toSubunit(tx.getAmount()))
                    .customerId(tx.getCustomerId())
                    .message("Razorpay order created successfully")
                    .build();

        } catch (PaymentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new PaymentException("Failed to create Razorpay order: " + ex.getMessage());
        }
    }

    @Override
    public void verifyPayment(RazorpayVerifyRequest request) {
        PaymentTransaction tx = repository.findById(request.getPaymentId())
                .orElseThrow(() -> new PaymentException("Payment not found"));

        if (tx.getProviderOrderId() == null) {
            throw new PaymentException("Provider order ID missing");
        }

        if (!tx.getProviderOrderId().equals(request.getRazorpayOrderId())) {
            tx.setStatus(PaymentStatus.FAILED);
            tx.setFailureReason("Razorpay order ID mismatch");
            repository.save(tx);
            throw new PaymentException("Order ID mismatch");
        }

        String payload = request.getRazorpayOrderId() + "|" + request.getRazorpayPaymentId();
        String expectedSignature = hmacSha256Hex(payload, razorpayProperties.getKeySecret());

        if (!expectedSignature.equals(request.getRazorpaySignature())) {
            tx.setStatus(PaymentStatus.FAILED);
            tx.setFailureReason("Invalid Razorpay signature");
            repository.save(tx);
            throw new PaymentException("Signature verification failed");
        }

        tx.setProviderPaymentId(request.getRazorpayPaymentId());
        tx.setSignature(request.getRazorpaySignature());
        tx.setStatus(PaymentStatus.SUCCESS);
        tx.setFailureReason(null);

        repository.save(tx);
    }

    private long toSubunit(BigDecimal amount) {
        return amount.multiply(BigDecimal.valueOf(100)).longValueExact();
    }

    private String hmacSha256Hex(String payload, String secret) {
        try {
            Mac sha256Hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey =
                    new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256Hmac.init(secretKey);
            byte[] hash = sha256Hmac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception ex) {
            throw new PaymentException("Failed to generate signature");
        }
    }
}