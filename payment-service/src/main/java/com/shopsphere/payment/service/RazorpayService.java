package com.shopsphere.payment.service;


import com.shopsphere.payment.dto.PaymentInitiateRequest;
import com.shopsphere.payment.dto.RazorpayInitiateResponse;
import com.shopsphere.payment.dto.RazorpayVerifyRequest;

public interface RazorpayService {
    RazorpayInitiateResponse createOrder(PaymentInitiateRequest request);
    void verifyPayment(RazorpayVerifyRequest request);
}