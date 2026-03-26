package com.shopsphere.payment.config;

import com.razorpay.RazorpayClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RazorpayClientConfig {

    @Bean
    public RazorpayClient razorpayClient(RazorpayProperties properties) throws Exception {
        return new RazorpayClient(properties.getKeyId(), properties.getKeySecret());
    }
}