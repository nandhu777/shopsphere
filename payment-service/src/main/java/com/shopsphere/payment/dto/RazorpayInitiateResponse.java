package  com.shopsphere.payment.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RazorpayInitiateResponse {
    private String paymentId;
    private String orderId;
    private String razorpayOrderId;
    private String razorpayKey;
    private String currency;
    private Long amount; // in paise
    private String customerId;
    private String message;
}