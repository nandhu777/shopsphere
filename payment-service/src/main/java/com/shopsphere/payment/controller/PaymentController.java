package com.shopsphere.payment.controller;


import com.shopsphere.payment.dto.PaymentInitiateRequest;
import com.shopsphere.payment.dto.PaymentStatusResponse;
import com.shopsphere.payment.dto.RazorpayInitiateResponse;
import com.shopsphere.payment.dto.RazorpayVerifyRequest;
import com.shopsphere.payment.service.PaymentService;
import com.shopsphere.payment.service.RazorpayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PaymentController {

    private final RazorpayService razorpayService;
    private final PaymentService paymentService;

    @PostMapping("/initiate")
    public ResponseEntity<RazorpayInitiateResponse> initiatePayment(
            @Valid @RequestBody PaymentInitiateRequest request) {
        return ResponseEntity.ok(razorpayService.createOrder(request));
    }

    @PostMapping("/razorpay/verify")
    public ResponseEntity<String> verifyRazorpayPayment(
            @Valid @RequestBody RazorpayVerifyRequest request) {
        razorpayService.verifyPayment(request);
        return ResponseEntity.ok("Payment verified successfully");
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentStatusResponse> getPaymentStatus(@PathVariable String paymentId) {
        return ResponseEntity.ok(paymentService.getPaymentStatus(paymentId));
    }
}